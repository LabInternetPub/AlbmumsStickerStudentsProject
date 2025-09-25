package com.tecnocampus.stickercollectionapp.domain;

import com.tecnocampus.stickercollectionapp.application.exceptions.InvalidActionException;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collected_sticker_id")
    private CollectedSticker collectedSticker;

    private float price;

    @ManyToOne
    @JoinColumn(name = "seller_id")
    private User seller;

    @ManyToOne
    @JoinColumn(name = "buyer_id")
    private User buyer;

    @Enumerated(EnumType.STRING)
    private TransactionState state;

    @Column(nullable = false, updatable = false, name = "published_date")
    private LocalDateTime publishedDate;

    @Column(name = "transaction_date")
    private LocalDateTime transactionDate;

    public Transaction() {}

    public Transaction(CollectedSticker collectedSticker, float price) {
        this.collectedSticker = collectedSticker;
        collectedSticker.block();
        this.price = price;
        this.seller = collectedSticker.getOwner();
        this.publishedDate = LocalDateTime.now();
        this.state = TransactionState.PENDING;
    }

    public Long getId() {
        return id;
    }

    public CollectedSticker getCollectedSticker() {
        return collectedSticker;
    }

    public float getPrice() {
        return price;
    }

    public User getSeller() {
        return seller;
    }

    public User getBuyer() {
        return buyer;
    }

    public TransactionState getState() {
        return state;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public void buySticker(User buyer) throws InvalidActionException {
        if(Objects.requireNonNull(state) != TransactionState.PENDING) {
            throw new InvalidActionException("Transaction cannot be modified");
        }
        this.buyer = buyer;
        this.state = TransactionState.COMPLETED;
        this.transactionDate = LocalDateTime.now();
        collectedSticker.unblock();
    }


    public LocalDateTime getPublishedDate() {
        return publishedDate;
    }

    public void cancel() throws InvalidActionException {
        if (Objects.requireNonNull(state) == TransactionState.PENDING) {
            state = TransactionState.CANCELLED;
            collectedSticker.unblock();
        } else {
            throw new InvalidActionException("Transaction can't be cancelled");
        }
    }
}