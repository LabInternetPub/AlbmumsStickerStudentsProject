package com.tecnocampus.stickercollectionapp.api;

import com.tecnocampus.stickercollectionapp.application.dto.*;
import com.tecnocampus.stickercollectionapp.application.dto.details.TradeDetails;
import com.tecnocampus.stickercollectionapp.application.dto.views.*;
import com.tecnocampus.stickercollectionapp.application.exceptions.InsufficientBalanceException;
import com.tecnocampus.stickercollectionapp.application.service.TransactionService;
import com.tecnocampus.stickercollectionapp.application.exceptions.InvalidActionException;
import com.tecnocampus.stickercollectionapp.application.exceptions.InvalidParamsException;
import com.tecnocampus.stickercollectionapp.application.exceptions.NotFoundException;
import com.tecnocampus.stickercollectionapp.application.service.TradeService;
import com.tecnocampus.stickercollectionapp.application.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/premium")
public class PremiumRestController {

    UserService userService;
    TransactionService transactionService;
    TradeService tradeService;

    public PremiumRestController(UserService userService,TransactionService transactionService,
                                 TradeService tradeService) {
        this.userService = userService;
        this.transactionService = transactionService;
        this.tradeService = tradeService;
    }

    //region MESSAGES ENDPOINTS -------------------------------------------------------------------------------------------------

    // Sprint 2 - Student 3 - Task 3 & 4
    // Sprint 4 - Student 2 - Task 2 (add oneTime parameter)
    @PostMapping("/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public DirectMessageSendDTO sendMessageToUser(@AuthenticationPrincipal Jwt principal, @RequestBody @Valid DirectMessageSendDTO message) throws NotFoundException, InvalidParamsException, InvalidActionException {
        String sender_email = principal.getSubject();
        return userService.sendMessage(sender_email, message.receiverEmail(), message.content(), message.oneTime()!=null && message.oneTime());
    }

    //endregion

    //region STICKERS ENDPOINTS -------------------------------------------------------------------------------------------------

    // Sprint 4 - Student 1 - Task 2
    @GetMapping("stickers/spare")
    public List<UserWithStickersIHaveView> getUsersThatHaveASpareOfTheStickerIAmInterestedIn(@AuthenticationPrincipal Jwt principal, @RequestBody @Valid StickerIdDTO stickerIdDTO) throws NotFoundException {
        String user_email = principal.getSubject();
        return userService.getUsersThatHaveASpareOfTheStickerIAmInterestedIn(user_email,stickerIdDTO);
    }

    // Sprint 4 - Student 1 - Task 1
    // gifting a sticker to another user from an album they are not collecting creates a new collection for the receiver
    @PostMapping("/stickers/gift")
    @ResponseStatus(HttpStatus.CREATED)
    public CollectedStickerView giftSticker(@AuthenticationPrincipal Jwt principal, @RequestBody @Valid GiftDTO giftDTO) throws NotFoundException, InvalidActionException {
        String sender_email = principal.getSubject();
        return userService.giveSticker(sender_email, giftDTO);
    }

    //endregion

    // region TRANSACTIONS ENDPOINTS -------------------------------------------------------------------------------------------------

    // Sprint 3 - Student 3 - Task 1
    @PostMapping("/transactions")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionOfferView publishStickerForSale(@AuthenticationPrincipal Jwt principal, @RequestBody @Valid TransactionOfferDTO transactionOfferDTO) throws InvalidParamsException, InvalidActionException, NotFoundException {
        String seller_email = principal.getSubject();
        return transactionService.publishStickerForSale(transactionOfferDTO, seller_email);
    }

    // Sprint 3 - Student 3 - Task 2.1
    // Users can buy stickers from all albums, the collection is created when the user buys the first sticker
    @PutMapping("/transactions/{transaction_id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public TransactionView buySticker(@AuthenticationPrincipal Jwt principal, @PathVariable Long transaction_id) throws InvalidActionException, NotFoundException, InsufficientBalanceException {
        String buyer_email = principal.getSubject();
        return transactionService.buySticker(transaction_id, buyer_email);
    }

    // Sprint 3 - Student 3 - Task 2.2
    @DeleteMapping("/transactions/{transaction_id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public TransactionOfferView cancelTransaction(@AuthenticationPrincipal Jwt principal, @PathVariable Long transaction_id) throws NotFoundException, InvalidActionException {
        String user_email = principal.getSubject();
        return transactionService.cancelTransaction(user_email, transaction_id);
    }

    //endregion

    //region TRADES ENDPOINTS -------------------------------------------------------------------------------------------------

    // Sprint 4 - Student 1 - Task 3.1
    // Start a trade with another user, after 5 minutes without interaction the trade is expired and the stickers unblocked
    @PostMapping("/trades")
    @ResponseStatus(HttpStatus.CREATED)
    public TradeView createStickerTrade(@AuthenticationPrincipal Jwt principal, @RequestBody @Valid TradeDTO tradeDTO) throws NotFoundException, InvalidParamsException {
        String initiator_email = principal.getSubject();
        return tradeService.createStickerTrade(initiator_email, tradeDTO);
    }

    // Sprint 4 - Student 3 - Task 2
    // Bulk trade with another user, after 5 minutes without interaction the trade is expired and the stickers unblocked
    @PostMapping("/trades/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    public TradeDetails createBulkStickerTrade(@AuthenticationPrincipal Jwt principal, @RequestBody @Valid TradeDTO tradeDTO) throws NotFoundException, InvalidParamsException {
        String initiator_email = principal.getSubject();
        return tradeService.createBulkStickerTrade(initiator_email, tradeDTO);
    }

    // Sprint 4 - Student 1 - Task 3.2
    @PutMapping("/trades/{trade_id}/request")
    @ResponseStatus(HttpStatus.OK)
    public TradeView requestStickerForTrade(@AuthenticationPrincipal Jwt principal, @PathVariable Long trade_id, @RequestBody @Valid StickerIdDTO stickerIdDTO) throws NotFoundException, InvalidActionException, InvalidParamsException {
        String user_email = principal.getSubject();
        return tradeService.requestSticker(user_email, trade_id, stickerIdDTO);
    }

    @DeleteMapping("/trades/{trade_id}/request")
    @ResponseStatus(HttpStatus.OK)
    public TradeView removeRequestedStickerForTrade(@AuthenticationPrincipal Jwt principal, @PathVariable Long trade_id, @RequestBody @Valid StickerIdDTO stickerIdDTO) throws NotFoundException, InvalidActionException, InvalidParamsException {
        String user_email = principal.getSubject();
        return tradeService.removeRequestedSticker(user_email, trade_id, stickerIdDTO);
    }

    // Sprint 4 - Student 1 - Task 3.3
    @PutMapping("/trades/{trade_id}/offer")
    @ResponseStatus(HttpStatus.OK)
    public TradeView offerStickerForTrade(@AuthenticationPrincipal Jwt principal, @PathVariable Long trade_id, @RequestBody @Valid StickerIdDTO stickerIdDTO) throws NotFoundException, InvalidActionException, InvalidParamsException {
        String user_email = principal.getSubject();
        return tradeService.offerSticker(user_email, trade_id, stickerIdDTO);
    }

    @DeleteMapping("/trades/{trade_id}/offer")
    @ResponseStatus(HttpStatus.OK)
    public TradeView removeOfferedStickerForTrade(@AuthenticationPrincipal Jwt principal, @PathVariable Long trade_id, @RequestBody @Valid StickerIdDTO stickerIdDTO) throws NotFoundException, InvalidActionException, InvalidParamsException {
        String user_email = principal.getSubject();
        return tradeService.removeOfferedSticker(user_email, trade_id, stickerIdDTO);
    }

    // Sprint 4 - Student 1 - Task 4.1
    // Sprint 4 - Student 3 - Task 3.1
    // Both users must accept the trade for it to be completed
    // If the trade contains a sticker from an album the user is not collecting, a new collection is created for the user
    @PutMapping("/trades/{trade_id}/accept")
    @ResponseStatus(HttpStatus.OK)
    public TradeView acceptTrade(@AuthenticationPrincipal Jwt principal, @PathVariable Long trade_id) throws NotFoundException, InvalidActionException {
        String user_email = principal.getSubject();
        return tradeService.acceptTrade(user_email, trade_id);
    }

    // Sprint 4 - Student 1 - Task 4.2
    // Sprint 4 - Student 3 - Task 3.2
    // Both users must decline the trade for it to be cancelled
    @PutMapping("/trades/{trade_id}/decline")
    @ResponseStatus(HttpStatus.OK)
    public TradeView declineTrade(@AuthenticationPrincipal Jwt principal, @PathVariable Long trade_id) throws NotFoundException, InvalidActionException {
        String user_email = principal.getSubject();
        return tradeService.declineTrade(user_email, trade_id);
    }

    //endregion

}
