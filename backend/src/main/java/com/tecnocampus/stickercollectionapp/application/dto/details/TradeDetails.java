package com.tecnocampus.stickercollectionapp.application.dto.details;

import com.tecnocampus.stickercollectionapp.application.dto.UserDTO;
import com.tecnocampus.stickercollectionapp.application.dto.views.CollectedStickerView;
import com.tecnocampus.stickercollectionapp.application.mapper.MapperHelper;
import com.tecnocampus.stickercollectionapp.domain.Trade;
import com.tecnocampus.stickercollectionapp.domain.TradeStatus;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

public record TradeDetails(UserDTO initiator, UserDTO receiver, TradeStatus status, LocalDateTime creationDate, LocalDateTime lastUpdate, List<CollectedStickerView> offeredStickers, List<CollectedStickerView> requestedStickers) {
    public TradeDetails(Trade trade) {
        this(MapperHelper.mapUserToDTO(trade.getInitiator()),
                MapperHelper.mapUserToDTO(trade.getReceiver()), trade.getStatus(),
                trade.getCreationDate().truncatedTo(ChronoUnit.SECONDS),
                trade.getLastUpdate().truncatedTo(ChronoUnit.SECONDS),
                trade.getInitiatorStickers().stream().map(CollectedStickerView::new).toList(),
                trade.getReceiverStickers().stream().map(CollectedStickerView::new).toList());
    }
}
