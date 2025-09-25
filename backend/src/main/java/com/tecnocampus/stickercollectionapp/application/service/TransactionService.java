package com.tecnocampus.stickercollectionapp.application.service;

import com.tecnocampus.stickercollectionapp.application.dto.TransactionOfferDTO;
import com.tecnocampus.stickercollectionapp.application.dto.views.TransactionOfferView;
import com.tecnocampus.stickercollectionapp.application.dto.views.TransactionView;
import com.tecnocampus.stickercollectionapp.application.exceptions.InsufficientBalanceException;
import com.tecnocampus.stickercollectionapp.application.exceptions.InvalidActionException;
import com.tecnocampus.stickercollectionapp.application.exceptions.InvalidParamsException;
import com.tecnocampus.stickercollectionapp.application.exceptions.NotFoundException;
import com.tecnocampus.stickercollectionapp.domain.*;
import com.tecnocampus.stickercollectionapp.domain.IDs.SectionId;
import com.tecnocampus.stickercollectionapp.domain.IDs.StickerId;
import com.tecnocampus.stickercollectionapp.persistence.CollectedStickerRepository;
import com.tecnocampus.stickercollectionapp.persistence.StickerRepository;
import com.tecnocampus.stickercollectionapp.persistence.TransactionRepository;
import com.tecnocampus.stickercollectionapp.persistence.UserRepository;
import com.tecnocampus.stickercollectionapp.util.ServiceHelper;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;


import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CollectedStickerRepository collectedStickerRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final StickerRepository stickerRepository;
    private final ServiceHelper helper;
    private final StickerService stickerService;

    public TransactionService(TransactionRepository transactionRepository, CollectedStickerRepository collectedStickerRepository,
                              UserRepository userRepository, UserService userService, StickerRepository stickerRepository, ServiceHelper helper, StickerService stickerService) {
        this.transactionRepository = transactionRepository;
        this.collectedStickerRepository = collectedStickerRepository;
        this.userRepository = userRepository;
        this.userService = userService;
        this.stickerRepository = stickerRepository;
        this.helper = helper;
        this.stickerService = stickerService;
    }

    @Transactional
    public TransactionOfferView publishStickerForSale(TransactionOfferDTO transactionOfferDTO, String sellerEmail) throws InvalidParamsException, InvalidActionException, NotFoundException {
        User seller = helper.findEntityOrThrow(sellerEmail, userRepository, "User");
        StickerId stickerId = new StickerId(transactionOfferDTO.stickerNumber(), new SectionId(transactionOfferDTO.albumId(), transactionOfferDTO.sectionNumber()));
        Sticker sticker = helper.findEntityOrThrow(stickerId, stickerRepository, "Sticker");
        CollectedSticker collectedSticker = collectedStickerRepository.findFirstByStickerAndCollection_UserAndBlockedIsFalse(sticker, seller)
                .orElseThrow(() -> new NotFoundException("You don't have a spare of this sticker"));

        if (transactionOfferDTO.price() <= 0) {
            throw new InvalidParamsException("Price must be greater than 0");
        }

        if(!collectedSticker.getOwner().getEmail().equals(seller.getEmail())){
            throw new InvalidActionException("The sticker does not belong to the user");
        }

        if(collectedSticker.isBlocked()){
            throw new InvalidActionException("The sticker is being used in a transaction or trade");
        }

        Transaction transaction = new Transaction(collectedSticker, transactionOfferDTO.price());
        transactionRepository.save(transaction);
        return new TransactionOfferView(transaction);
    }

    public List<TransactionOfferView> listStickersForSale(String userEmail, Long albumId) {
        List<Transaction> transactions = transactionRepository.findByAlbumId(albumId);
        return transactions.stream()
                .map(TransactionOfferView::new)
                .filter(transactionOfferView -> !Objects.equals(transactionOfferView.sellerEmail(), userEmail))
                .collect(Collectors.toList());
    }

    @Transactional
    public TransactionOfferView cancelTransaction(String userEmail, Long transactionId) throws NotFoundException, InvalidActionException {
        User user = helper.findEntityOrThrow(userEmail, userRepository, "User");
        Transaction transaction = helper.findEntityOrThrow(transactionId, transactionRepository, "Transaction");
        if(!transaction.getSeller().getEmail().equals(user.getEmail())){
            throw new InvalidActionException("You can't cancel a transaction that is not yours");
        }
        transaction.cancel();
        return new TransactionOfferView(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionView buySticker(Long transactionId, String buyerEmail) throws NotFoundException, InvalidActionException, InsufficientBalanceException {
        Transaction transaction = helper.findEntityOrThrow(transactionId, transactionRepository, "Transaction");
        User buyer = helper.findEntityOrThrow(buyerEmail, userRepository, "User");
        User seller = transaction.getSeller();

        if(transaction.getSeller().getEmail().equals(buyerEmail))
            throw new InvalidActionException("You can't buy your own sticker");

        if(!buyer.buySticker(transaction))
            throw new InsufficientBalanceException("You don't have enough balance to buy this sticker");

        seller.sellSticker(transaction);

        Collection collection = userService.getOrCreateCollection(buyer, transaction.getCollectedSticker().getSticker().getSection().getAlbum());
        transaction.getCollectedSticker().setCollection(collection);
        transaction.buySticker(buyer);
        stickerService.checkIfUserCompletedCollection(collection);
        return new TransactionView(transaction);
    }


}