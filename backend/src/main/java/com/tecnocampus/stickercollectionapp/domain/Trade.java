package com.tecnocampus.stickercollectionapp.domain;

import com.tecnocampus.stickercollectionapp.application.dto.TradeDTO;
import com.tecnocampus.stickercollectionapp.application.exceptions.InvalidActionException;
import com.tecnocampus.stickercollectionapp.application.exceptions.InvalidParamsException;
import jakarta.persistence.*;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.data.annotation.CreatedDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Trade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User initiator;

    @ManyToOne
    private User receiver;

    @Enumerated(EnumType.STRING)
    private TradeStatus status = TradeStatus.PENDING;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime creationDate;

    @CreatedDate
    @Column(nullable = false)
    private LocalDateTime lastUpdate;

    @ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    private List<CollectedSticker> initiatorStickers = new ArrayList<>();

    @ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    private List<CollectedSticker> receiverStickers = new ArrayList<>();

    public Trade() {
    }

    public Trade (User initiator, User receiver) throws InvalidParamsException {
        this.checkUsersAreDifferent(initiator, receiver);
        this.initiator = initiator;
        this.receiver = receiver;
    }

    public Trade(User initiator, User receiver, List<CollectedSticker> initiatorStickers, List<CollectedSticker> receiverStickers) throws InvalidParamsException {
        this.checkUsersAreDifferent(initiator, receiver);
        this.initiator = initiator;
        this.receiver = receiver;
        this.initiatorStickers = initiatorStickers;
        this.receiverStickers = receiverStickers;
        this.checkIfStickersAreValid(this.initiatorStickers, this.receiverStickers);
        this.blockStickers(this.initiatorStickers);
        this.blockStickers(this.receiverStickers);
        this.creationDate = LocalDateTime.now();
        this.lastUpdate = LocalDateTime.now();
    }

    public Trade(User initiator, User receiver, TradeDTO tradeDTO) throws InvalidParamsException {
        this.checkUsersAreDifferent(initiator, receiver);
        this.initiator = initiator;
        this.receiver = receiver;
        this.initiatorStickers = ObjectUtils.defaultIfNull(tradeDTO.initiatorStickers(), new ArrayList<>());
        this.receiverStickers = ObjectUtils.defaultIfNull(tradeDTO.receiverStickers(), new ArrayList<>());
        this.status = ObjectUtils.defaultIfNull(tradeDTO.status(), TradeStatus.PENDING);
        this.creationDate = ObjectUtils.defaultIfNull(tradeDTO.creationDate(), LocalDateTime.now());
        this.lastUpdate = ObjectUtils.defaultIfNull(tradeDTO.lastUpdate(), LocalDateTime.now());
        this.blockStickers(this.initiatorStickers);
        this.blockStickers(this.receiverStickers);
    }

    private void checkUsersAreDifferent(User initiator, User receiver) throws InvalidParamsException {
        if(initiator.equals(receiver))
            throw new InvalidParamsException("You cannot trade with yourself");
    }


    public Long getId() {
        return id;
    }

    public User getInitiator() {
        return initiator;
    }

    public User getReceiver() {
        return receiver;
    }

    public List<CollectedSticker> getInitiatorStickers() {
        return initiatorStickers;
    }

    public List<CollectedSticker> getReceiverStickers() {
        return receiverStickers;
    }

    public TradeStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void requestStickers(User user, List<CollectedSticker> stickers) throws InvalidParamsException, InvalidActionException {
        this.checkIfUserIsPartOfTrade(user);
        this.checkIfStickersAreValid(stickers);
        if(user.equals(this.initiator))
            this.initiatorRequestsStickers(stickers);
        else
            this.receiverRequestsStickers(stickers);
    }

    public void offerStickers(User user, List<CollectedSticker> stickers) throws InvalidParamsException, InvalidActionException {
        this.checkIfUserIsPartOfTrade(user);
        this.checkIfStickersAreValid(stickers);
        if(user.equals(this.initiator))
            this.initiatorOffersStickers(stickers);
        else
            this.receiverOffersStickers(stickers);
    }

    public void removeOfferedStickers(User user, List<Sticker> stickers) throws InvalidActionException, InvalidParamsException {
        this.checkIfUserIsPartOfTrade(user);
        List<CollectedSticker> collectedStickers = this.findStickersInList(stickers, user.equals(this.initiator) ? this.initiatorStickers : this.receiverStickers);
        this.checkIfStickersAreValid(collectedStickers);
        if(user.equals(this.initiator))
            this.initiatorRemovesOfferedStickers(collectedStickers);
        else
            this.receiverRemovesOfferedStickers(collectedStickers);
    }

    public void removeRequestedStickers(User user, List<Sticker> stickers) throws InvalidActionException, InvalidParamsException {
        this.checkIfUserIsPartOfTrade(user);
        List<CollectedSticker> collectedStickers = this.findStickersInList(stickers, user.equals(this.receiver) ? this.initiatorStickers : this.receiverStickers);
        this.checkIfStickersAreValid(collectedStickers);
        if(user.equals(this.initiator))
            this.initiatorRemovesRequestedStickers(collectedStickers);
        else
            this.receiverRemovesRequestedStickers(collectedStickers);
    }

    public TradeStatus acceptTrade(User user) throws InvalidActionException {
        this.checkIfTradeCanBeAccepted(user);
        this.checkIfUserIsPartOfTrade(user);

        if(user.equals(this.initiator))
            this.initiatorAcceptsTrade();
        else
            this.receiverAcceptsTrade();

        this.lastUpdate = LocalDateTime.now();
        return status;
    }

    public TradeStatus declineTrade(User user) throws InvalidActionException {
        this.checkIfTradeCanBeDeclined();
        this.checkIfUserIsPartOfTrade(user);

        if(user.equals(this.initiator))
            this.initiatorDeclinesTrade();
        else
            this.receiverDeclinesTrade();

        this.lastUpdate = LocalDateTime.now();
        return status;
    }

    public User getOtherUser(User user) throws InvalidActionException {
        checkIfUserIsPartOfTrade(user);
        return user.equals(this.initiator) ? this.receiver : this.initiator;
    }

    // region Private helper methods ---------------------------------------------------------------------------------------------

    private void blockStickers(List<CollectedSticker> stickers) {
        stickers.forEach(CollectedSticker::block);
    }

    private void checkIfUserIsPartOfTrade(User user) throws InvalidActionException {
        if(!user.equals(this.initiator) && !user.equals(this.receiver))
            throw new InvalidActionException("The user is not part of the trade");
    }

    private void checkIfStickersAreValid(List<CollectedSticker> stickers) throws InvalidParamsException {
        if(stickers == null || stickers.isEmpty())
            throw new InvalidParamsException("The stickers cannot be empty");
    }

    private void checkIfStickersAreValid(List<CollectedSticker> initiatorStickers, List<CollectedSticker> receiverStickers) throws InvalidParamsException {
        if(initiatorStickers == null || receiverStickers == null || initiatorStickers.isEmpty() || receiverStickers.isEmpty())
            throw new InvalidParamsException("No stickers to trade");
        if(initiatorStickers.size() != receiverStickers.size())
            throw new InvalidParamsException("The number of stickers must be the same");
        if(initiatorStickers.stream().anyMatch(s -> receiverStickers.stream().anyMatch(s2 -> s.getSticker().equals(s2.getSticker()))))
            throw new InvalidParamsException("The same sticker cannot be offered and requested on a bulk trade");
    }

    private void initiatorOffersStickers(List<CollectedSticker> stickers) throws InvalidParamsException {
        switch (this.status) {
            case PENDING, DECLINED_BY_RECEIVER, DECLINED_BY_INITIATOR, ACCEPTED_BY_RECEIVER -> this.offerStickersToReceiver(stickers);
            case  ACCEPTED_BY_INITIATOR -> throw new InvalidParamsException("You have already accepted the trade");
            default -> throw new InvalidParamsException("The trade cannot be modified");
        }
    }

    private void receiverOffersStickers(List<CollectedSticker> stickers) throws InvalidParamsException {
        switch (this.status) {
            case PENDING, DECLINED_BY_RECEIVER, DECLINED_BY_INITIATOR, ACCEPTED_BY_INITIATOR -> this.offerStickersToInitiator(stickers);
            case ACCEPTED_BY_RECEIVER -> throw new InvalidParamsException("You have already accepted the trade");
            default -> throw new InvalidParamsException("The trade cannot be modified");
        }
    }

    private void initiatorRequestsStickers(List<CollectedSticker> stickers) throws InvalidParamsException {
        switch (this.status) {
            case PENDING, DECLINED_BY_RECEIVER, DECLINED_BY_INITIATOR, ACCEPTED_BY_RECEIVER -> this.requestStickersFromReceiver(stickers);
            case ACCEPTED_BY_INITIATOR -> throw new InvalidParamsException("You have already accepted the trade");
            default -> throw new InvalidParamsException("The trade cannot be modified");
        }
    }

    private void receiverRequestsStickers(List<CollectedSticker> stickers) throws InvalidParamsException {
        switch (this.status) {
            case PENDING, DECLINED_BY_RECEIVER, DECLINED_BY_INITIATOR, ACCEPTED_BY_INITIATOR -> this.requestStickersFromInitiator(stickers);
            case ACCEPTED_BY_RECEIVER -> throw new InvalidParamsException("You have already accepted the trade");
            default -> throw new InvalidParamsException("The trade cannot be modified");
        }
    }

    private List<CollectedSticker> findStickersInList(List<Sticker> stickers, List<CollectedSticker> collectedStickers) {
        return collectedStickers.stream().filter(cs -> stickers.contains(cs.getSticker())).toList();
    }

    private void initiatorRemovesOfferedStickers(List<CollectedSticker> stickers) throws InvalidActionException {
        switch (this.status) {
            case PENDING, DECLINED_BY_RECEIVER, DECLINED_BY_INITIATOR, ACCEPTED_BY_RECEIVER -> this.initiatorRemovesOfferedStickersFromSelf(stickers);
            case ACCEPTED_BY_INITIATOR -> throw new InvalidActionException("You have already accepted the trade");
            default -> throw new InvalidActionException("The trade cannot be modified");
        }
    }

    private void receiverRemovesOfferedStickers(List<CollectedSticker> stickers) throws InvalidActionException {
        switch (this.status) {
            case PENDING, DECLINED_BY_RECEIVER, DECLINED_BY_INITIATOR, ACCEPTED_BY_INITIATOR -> this.receiverRemovesOfferedStickersFromSelf(stickers);
            case ACCEPTED_BY_RECEIVER -> throw new InvalidActionException("You have already accepted the trade");
            default -> throw new InvalidActionException("The trade cannot be modified");
        }
    }

    private void initiatorRemovesRequestedStickers(List<CollectedSticker> stickers) throws InvalidActionException {
        switch (this.status) {
            case PENDING, DECLINED_BY_RECEIVER, DECLINED_BY_INITIATOR, ACCEPTED_BY_RECEIVER -> this.initiatorRemovesRequestedStickersFromReceiver(stickers);
            case ACCEPTED_BY_INITIATOR -> throw new InvalidActionException("You have already accepted the trade");
            default -> throw new InvalidActionException("The trade cannot be modified");
        }
    }

    private void receiverRemovesRequestedStickers(List<CollectedSticker> stickers) throws InvalidActionException {
        switch (this.status) {
            case PENDING, DECLINED_BY_RECEIVER, DECLINED_BY_INITIATOR, ACCEPTED_BY_INITIATOR -> this.receiverRemovesRequestedStickersFromInitiator(stickers);
            case ACCEPTED_BY_RECEIVER -> throw new InvalidActionException("You have already accepted the trade");
            default -> throw new InvalidActionException("The trade cannot be modified");
        }
    }

    private void initiatorRemovesOfferedStickersFromSelf(List<CollectedSticker> stickers) {
        this.removeStickersFromInitiatorList(stickers);
    }

    private void receiverRemovesRequestedStickersFromInitiator(List<CollectedSticker> stickers) {
        this.removeStickersFromInitiatorList(stickers);
    }

    private void removeStickersFromInitiatorList(List<CollectedSticker> stickers) {
        for(CollectedSticker sticker : stickers) {
            this.initiatorStickers.remove(sticker);
            sticker.unblock();
        }
        this.status = TradeStatus.PENDING;
        lastUpdate = LocalDateTime.now();
    }

    private void receiverRemovesOfferedStickersFromSelf(List<CollectedSticker> stickers) {
        this.removeStickersFromReceiverList(stickers);
    }

    private void initiatorRemovesRequestedStickersFromReceiver(List<CollectedSticker> stickers) {
        this.removeStickersFromReceiverList(stickers);
    }

    private void removeStickersFromReceiverList(List<CollectedSticker> stickers) {
        for(CollectedSticker sticker : stickers) {
            this.receiverStickers.remove(sticker);
            sticker.unblock();
        }
        this.status = TradeStatus.PENDING;
        lastUpdate = LocalDateTime.now();
    }

    private void offerStickersToReceiver(List<CollectedSticker> stickers) throws InvalidParamsException {
        this.addStickersToInitiatorsList(stickers);
    }

    private void requestStickersFromInitiator(List<CollectedSticker> stickers) throws InvalidParamsException {
        this.addStickersToInitiatorsList(stickers);
    }

    private void addStickersToInitiatorsList(List<CollectedSticker> stickers) throws InvalidParamsException {
        for(CollectedSticker sticker : stickers) {
            if (this.initiatorStickers.stream().anyMatch(s -> s.getSticker().equals(sticker.getSticker())))
                throw new InvalidParamsException("The sticker is already being offered");
            if (this.receiverStickers.stream().anyMatch(s -> s.getSticker().equals(sticker.getSticker())))
                throw new InvalidParamsException("The sticker is being requested");
            this.initiatorStickers.add(sticker);
            sticker.block();
        }
        this.status = TradeStatus.PENDING;
        lastUpdate = LocalDateTime.now();
    }

    private void offerStickersToInitiator(List<CollectedSticker> stickers) throws InvalidParamsException {
        this.addStickersToReceiversList(stickers);
    }

    private void requestStickersFromReceiver(List<CollectedSticker> stickers) throws InvalidParamsException {
        this.addStickersToReceiversList(stickers);
    }

    private void addStickersToReceiversList(List<CollectedSticker> stickers) throws InvalidParamsException {
        for(CollectedSticker sticker : stickers) {
            if (this.initiatorStickers.stream().anyMatch(s -> s.getSticker().equals(sticker.getSticker())))
                throw new InvalidParamsException("The sticker is already being offered");
            if (this.receiverStickers.stream().anyMatch(s -> s.getSticker().equals(sticker.getSticker())))
                throw new InvalidParamsException("The sticker is being requested");
            this.receiverStickers.add(sticker);
            sticker.block();
        }
        this.status = TradeStatus.PENDING;
        lastUpdate = LocalDateTime.now();
    }

    private void checkIfTradeCanBeAccepted(User user) throws InvalidActionException {
        switch (this.status) {
            case PENDING -> {
                if(this.initiatorStickers.size() == this.receiverStickers.size())
                    return;
                throw new InvalidActionException("The trade cannot be accepted");
            }
            case DECLINED_BY_INITIATOR -> {
                if(user.equals(this.initiator)&& this.initiatorStickers.size() == this.receiverStickers.size())
                    return;
                throw new InvalidActionException("The trade cannot be accepted");
            }
            case DECLINED_BY_RECEIVER -> {
                if(user.equals(this.receiver) && this.initiatorStickers.size() == this.receiverStickers.size())
                    return;
                throw new InvalidActionException("The trade cannot be accepted");
            }
            case ACCEPTED_BY_INITIATOR, ACCEPTED_BY_RECEIVER -> {}
            default -> throw new InvalidActionException("The trade cannot be accepted");
        }
    }

    private void checkIfTradeCanBeDeclined() throws InvalidActionException {
        switch (this.status) {
            case PENDING, ACCEPTED_BY_INITIATOR, ACCEPTED_BY_RECEIVER, DECLINED_BY_INITIATOR, DECLINED_BY_RECEIVER -> {}
            default -> throw  new InvalidActionException("The trade cannot be declined");
        }
    }

    private void initiatorAcceptsTrade() throws InvalidActionException {
        switch (this.status) {
            case PENDING, DECLINED_BY_INITIATOR -> this.status = TradeStatus.ACCEPTED_BY_INITIATOR;
            case ACCEPTED_BY_INITIATOR -> throw new InvalidActionException("You have already accepted the trade");
            case DECLINED_BY_RECEIVER ->  {}
            case ACCEPTED_BY_RECEIVER -> this.status = TradeStatus.COMPLETED;
            default -> throw new InvalidActionException("The trade cannot be modified");
        }
    }

    private void receiverAcceptsTrade() throws InvalidActionException {
        switch (this.status) {
            case PENDING, DECLINED_BY_RECEIVER -> this.status = TradeStatus.ACCEPTED_BY_RECEIVER;
            case ACCEPTED_BY_RECEIVER -> throw new InvalidActionException("You have already accepted the trade");
            case DECLINED_BY_INITIATOR ->  {}
            case ACCEPTED_BY_INITIATOR -> this.status = TradeStatus.COMPLETED;
            default -> throw new InvalidActionException("The trade cannot be modified");
        }
    }

    private void initiatorDeclinesTrade() throws InvalidActionException {
        switch (this.status) {
            case PENDING, ACCEPTED_BY_RECEIVER, ACCEPTED_BY_INITIATOR -> this.status = TradeStatus.DECLINED_BY_INITIATOR;
            case DECLINED_BY_INITIATOR -> throw new InvalidActionException("You have already declined the trade");
            case DECLINED_BY_RECEIVER ->  this.status = TradeStatus.CANCELED;
            default -> throw new InvalidActionException("The trade cannot be modified");
        }
    }

    private void receiverDeclinesTrade() throws InvalidActionException {
        switch (this.status) {
            case PENDING, ACCEPTED_BY_INITIATOR, ACCEPTED_BY_RECEIVER -> this.status = TradeStatus.DECLINED_BY_RECEIVER;
            case DECLINED_BY_RECEIVER -> throw new InvalidActionException("You have already declined the trade");
            case DECLINED_BY_INITIATOR ->  this.status = TradeStatus.CANCELED;
            default -> throw new InvalidActionException("The trade cannot be modified");
        }
    }

    private void checkIfTradeHasExpired() throws InvalidActionException {
        if(this.lastUpdate.plusMinutes(5).isBefore(LocalDateTime.now()))
            throw new InvalidActionException("The trade has expired");
    }

    public void expireTrade() {
        switch (this.status) {
            case CANCELED, COMPLETED, EXPIRED -> {}
            default -> {
                this.status = TradeStatus.EXPIRED;
                this.lastUpdate = LocalDateTime.now();
                this.initiatorStickers.forEach(CollectedSticker::unblock);
                this.receiverStickers.forEach(CollectedSticker::unblock);
            }
        }
    }

    // endregion

}