package com.tecnocampus.stickercollectionapp.domain;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "forum_message")
public class ForumMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String content;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime dateSent;

    @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.ALL)
    @JoinColumn(name = "user_email")
    private User sender;

    @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.ALL)
    private Forum receiver;

    public ForumMessage() {
    }

    public ForumMessage(User sender, Forum receiver, String content, LocalDateTime dateSent) {
        this.sender = sender;
        this.content = content;
        this.dateSent = Objects.requireNonNullElseGet(dateSent, LocalDateTime::now).truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
        this.receiver = receiver;
    }

    public ForumMessage(User sender, Forum receiver, String content) {
        this(sender,receiver,content,LocalDateTime.now());
    }

    @ManyToMany(cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinTable(
            name = "read_by",
            joinColumns = @JoinColumn(name = "message_id"),
            inverseJoinColumns = @JoinColumn(name = "user_email")
    )
    private List<User> readBy = new ArrayList<>();

    public void readBy(User user) {
        if(!readBy.contains(user)) {
            readBy.add(user);
        }
    }

    public Forum getReceiver() {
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
