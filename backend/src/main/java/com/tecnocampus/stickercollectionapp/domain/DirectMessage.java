package com.tecnocampus.stickercollectionapp.domain;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDateTime;

@Entity
@Table(name = "direct_message")
public class DirectMessage{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.ALL)
    @JoinColumn(name = "user_email")
    private User sender;

    private String content;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime dateSent;

    @ManyToOne
    private User receiver;

    private boolean read;

    private boolean oneTime;

    public DirectMessage() {
    }

    public DirectMessage(User sender, User receiver, String content, boolean oneTime) {
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
        this.dateSent = LocalDateTime.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
        this.read = false;
        this.oneTime = oneTime;
    }

    public boolean isOneTime() {
        return oneTime;
    }

    public boolean getRead() {
        return read;
    }

    public void setRead() {
        this.read = true;
    }

    public User getReceiver() {
        return receiver;
    }

    public User getSender() {
        return sender;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getDateSent() {
        return dateSent;
    }
}
