package com.tecnocampus.stickercollectionapp.application.dto.views;

import com.tecnocampus.stickercollectionapp.domain.Trade;
import com.tecnocampus.stickercollectionapp.domain.TradeStatus;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public record TradeView(UserView initiator, UserView receiver, TradeStatus status, LocalDateTime lastUpdate, int initiatorStickers, int receiverStickers) {
    public TradeView(Trade trade) {
        this(
                new UserView(trade.getInitiator()),
                new UserView(trade.getReceiver()),
                trade.getStatus(),
                trade.getLastUpdate().truncatedTo(ChronoUnit.SECONDS),
                trade.getInitiatorStickers().size(),
                trade.getReceiverStickers().size()
        );
    }
}
