package com.tecnocampus.stickercollectionapp.application.dto.views;

import com.tecnocampus.stickercollectionapp.domain.Transaction;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public record TransactionView(String sellerEmail, Long collectedStickerId, float price, String buyerEmail, LocalDateTime publishDate, LocalDateTime transactionDate, String state) {
    public TransactionView {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
    }

    public TransactionView(Transaction transaction) {
        this(
                transaction.getSeller().getEmail(),
                transaction.getCollectedSticker().getId(),
                transaction.getPrice(), transaction.getBuyer().getEmail(),
                transaction.getPublishedDate().truncatedTo(ChronoUnit.SECONDS),
                transaction.getTransactionDate().truncatedTo(ChronoUnit.SECONDS),
                transaction.getState().name()
        );
    }
}
