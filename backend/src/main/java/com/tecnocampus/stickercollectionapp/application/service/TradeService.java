package com.tecnocampus.stickercollectionapp.application.service;

import com.tecnocampus.stickercollectionapp.application.dto.StickerIdDTO;
import com.tecnocampus.stickercollectionapp.application.dto.TradeDTO;
import com.tecnocampus.stickercollectionapp.application.dto.details.TradeDetails;
import com.tecnocampus.stickercollectionapp.application.dto.views.TradeView;
import com.tecnocampus.stickercollectionapp.application.exceptions.InvalidActionException;
import com.tecnocampus.stickercollectionapp.application.exceptions.InvalidParamsException;
import com.tecnocampus.stickercollectionapp.application.exceptions.NotFoundException;
import com.tecnocampus.stickercollectionapp.domain.*;
import com.tecnocampus.stickercollectionapp.domain.IDs.SectionId;
import com.tecnocampus.stickercollectionapp.domain.IDs.StickerId;
import com.tecnocampus.stickercollectionapp.persistence.*;
import com.tecnocampus.stickercollectionapp.util.ServiceHelper;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class TradeService {

    private final TradeRepository tradeRepository;
    private final UserRepository userRepository;
    private final StickerRepository stickerRepository;
    private final CollectedStickerRepository collectedStickerRepository;
    private final UserService userService;
    private final CollectionRepository collectionRepository;
    private final TradeExpirationService tradeExpirationService;
    private final ServiceHelper helper;
    private final StickerService stickerService;

    public TradeService(TradeRepository tradeRepository, UserRepository userRepository,
                        StickerRepository stickerRepository, CollectedStickerRepository collectedStickerRepository,
                        UserService userService, CollectionRepository collectionRepository, TradeExpirationService tradeExpirationService, ServiceHelper helper, StickerService stickerService) {
        this.tradeRepository = tradeRepository;
        this.userRepository = userRepository;
        this.stickerRepository = stickerRepository;
        this.collectedStickerRepository = collectedStickerRepository;
        this.userService = userService;
        this.collectionRepository = collectionRepository;
        this.tradeExpirationService = tradeExpirationService;
        this.helper = helper;
        this.stickerService = stickerService;
    }

    @Transactional
    public TradeView createStickerTrade(String initiatorEmail, TradeDTO tradeDTO) throws NotFoundException, InvalidParamsException {
        User initiator = helper.findEntityOrThrow(initiatorEmail, userRepository, "Initiator");
        User receiver = helper.findEntityOrThrow(tradeDTO.receiverEmail(), userRepository, "Receiver");
        Trade trade = new Trade(initiator,receiver,tradeDTO);
        tradeRepository.save(trade);
        tradeExpirationService.tradeExpirationTimer(trade);
        return new TradeView(trade);
    }

    @Transactional
    public TradeDetails createBulkStickerTrade(String initiatorEmail, TradeDTO tradeDTO) throws NotFoundException, InvalidParamsException {
        User initiator = helper.findEntityOrThrow(initiatorEmail, userRepository, "Initiator");
        User receiver = helper.findEntityOrThrow(tradeDTO.receiverEmail(), userRepository, "Receiver");
        List<CollectedSticker> initiatorStickers = new ArrayList<>();
        List<CollectedSticker> receiverStickers = new ArrayList<>();
        for(Collection collection : collectionRepository.findCommonCollectionsByUsers(initiator, receiver)){
            initiatorStickers.addAll(collectedStickerRepository.findALlMissingStickers(initiator, receiver, collection.getAlbum()));
            receiverStickers.addAll(collectedStickerRepository.findALlMissingStickers(receiver, initiator, collection.getAlbum()));
        }
        if(initiatorStickers.size() != receiverStickers.size()) {
            if(initiatorStickers.size() > receiverStickers.size()) {
                initiatorStickers = initiatorStickers.subList(0, receiverStickers.size());
            } else {
                receiverStickers = receiverStickers.subList(0, initiatorStickers.size());
            }
        }
        Trade trade = new Trade(initiator,receiver,initiatorStickers,receiverStickers);
        tradeRepository.save(trade);
        tradeExpirationService.tradeExpirationTimer(trade);
        return new TradeDetails(trade);
    }

    @Transactional
    public TradeView requestSticker(String user_email, Long tradeId, StickerIdDTO stickerIdDTO) throws NotFoundException, InvalidActionException, InvalidParamsException {
        User user = helper.findEntityOrThrow(user_email, userRepository, "User");
        Trade trade = helper.findEntityOrThrow(tradeId, tradeRepository, "Trade");
        StickerId stickerId = new StickerId(stickerIdDTO.stickerNumber(),new SectionId(stickerIdDTO.albumId(), stickerIdDTO.sectionNumber()));
        Sticker sticker = helper.findEntityOrThrow(stickerId, stickerRepository, "Sticker");
        User otherUser = trade.getOtherUser(user);
        CollectedSticker collectedSticker = collectedStickerRepository.findFirstByStickerAndCollection_UserAndBlockedIsFalse(sticker,otherUser).orElseThrow(() -> new NotFoundException("User does not have a spare of the sticker"));
        trade.requestStickers(user, Collections.singletonList(collectedSticker));
        tradeExpirationService.tradeExpirationTimer(trade);
        return new TradeView(trade);
    }

    @Transactional
    public TradeView removeRequestedSticker(String user_email, Long tradeId, StickerIdDTO stickerIdDTO) throws NotFoundException, InvalidActionException, InvalidParamsException {
        User user = helper.findEntityOrThrow(user_email, userRepository, "User");
        Trade trade = helper.findEntityOrThrow(tradeId, tradeRepository, "Trade");
        StickerId stickerId = new StickerId(stickerIdDTO.stickerNumber(),new SectionId(stickerIdDTO.albumId(), stickerIdDTO.sectionNumber()));
        Sticker sticker = helper.findEntityOrThrow(stickerId, stickerRepository, "Sticker");
        trade.removeRequestedStickers(user, Collections.singletonList(sticker));
        tradeExpirationService.tradeExpirationTimer(trade);
        return new TradeView(trade);
    }

    @Transactional
    public TradeView offerSticker(String user_email, Long tradeId, StickerIdDTO stickerIdDTO) throws InvalidActionException, InvalidParamsException, NotFoundException {
        User user = helper.findEntityOrThrow(user_email, userRepository, "User");
        Trade trade = helper.findEntityOrThrow(tradeId, tradeRepository, "Trade");
        StickerId stickerId = new StickerId(stickerIdDTO.stickerNumber(),new SectionId(stickerIdDTO.albumId(), stickerIdDTO.sectionNumber()));
        Sticker sticker = helper.findEntityOrThrow(stickerId, stickerRepository, "Sticker");
        CollectedSticker collectedSticker = collectedStickerRepository.findFirstByStickerAndCollection_UserAndBlockedIsFalse(sticker,user).orElseThrow(() -> new NotFoundException("User does not have a spare of the sticker"));
        trade.offerStickers(user, Collections.singletonList(collectedSticker));
        tradeExpirationService.tradeExpirationTimer(trade);
        return new TradeView(trade);
    }

    @Transactional
    public TradeView removeOfferedSticker(String user_email, Long tradeId, StickerIdDTO stickerIdDTO) throws NotFoundException, InvalidActionException, InvalidParamsException {
        User user = helper.findEntityOrThrow(user_email, userRepository, "User");
        Trade trade = helper.findEntityOrThrow(tradeId, tradeRepository, "Trade");
        StickerId stickerId = new StickerId(stickerIdDTO.stickerNumber(),new SectionId(stickerIdDTO.albumId(), stickerIdDTO.sectionNumber()));
        Sticker sticker = helper.findEntityOrThrow(stickerId, stickerRepository, "Sticker");
        trade.removeOfferedStickers(user, Collections.singletonList(sticker));
        tradeExpirationService.tradeExpirationTimer(trade);
        return new TradeView(trade);
    }

    @Transactional
    public TradeView acceptTrade(String userEmail, Long tradeId) throws NotFoundException, InvalidActionException {
        User user = helper.findEntityOrThrow(userEmail, userRepository, "User");
        Trade trade = helper.findEntityOrThrow(tradeId, tradeRepository, "Trade");
        if(trade.acceptTrade(user) == TradeStatus.COMPLETED) {
            this.performTrade(trade);
        }
        tradeExpirationService.tradeExpirationTimer(trade);
        return new TradeView(trade);
    }

    @Transactional
    protected void performTrade(Trade trade){
        this.changeStickerCollection(trade.getReceiver(), trade.getInitiatorStickers());
        this.changeStickerCollection(trade.getInitiator(), trade.getReceiverStickers());
    }

    @Transactional
    protected void changeStickerCollection(User newOwner, List<CollectedSticker> collectedStickers) {
        for (CollectedSticker collectedSticker : collectedStickers) {
            Collection collection = userService.getOrCreateCollection(newOwner, collectedSticker.getSticker().getSection().getAlbum());
            collectedSticker.setCollection(collection);
            collectedSticker.unblock();
            stickerService.checkIfUserCompletedCollection(collection);
        }
    }

    @Transactional
    public TradeView declineTrade(String userEmail, Long tradeId) throws NotFoundException, InvalidActionException {
        User user = helper.findEntityOrThrow(userEmail, userRepository, "User");
        Trade trade = helper.findEntityOrThrow(tradeId, tradeRepository, "Trade");
        if(trade.declineTrade(user) == TradeStatus.CANCELED) {
            this.cancelTrade(trade);
        }
        tradeExpirationService.tradeExpirationTimer(trade);
        return new TradeView(trade);
    }

    @Transactional
    protected void cancelTrade(Trade trade) {
        for (CollectedSticker collectedSticker : trade.getInitiatorStickers()) {
            collectedSticker.unblock();
        }
        for (CollectedSticker collectedSticker : trade.getReceiverStickers()) {
            collectedSticker.unblock();
        }
    }

    public List<TradeDetails> listAllTrades() {
        return tradeRepository.findAll().stream().map(TradeDetails::new).toList();
    }
}
