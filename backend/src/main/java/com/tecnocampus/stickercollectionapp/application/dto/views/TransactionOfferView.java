package com.tecnocampus.stickercollectionapp.application.dto.views;

import com.tecnocampus.stickercollectionapp.domain.Transaction;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public record TransactionOfferView(String sellerEmail, Long collectedStickerId, float price, LocalDateTime publishedDate, String state) {
    public TransactionOfferView {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
    }

    public TransactionOfferView(Transaction transaction) {
        this(
                transaction.getSeller().getEmail(),
                transaction.getCollectedSticker().getId(),
                transaction.getPrice(),
                transaction.getPublishedDate().truncatedTo(ChronoUnit.SECONDS),
                transaction.getState().name()
        );
    }
}
