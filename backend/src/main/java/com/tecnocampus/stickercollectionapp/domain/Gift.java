package com.tecnocampus.stickercollectionapp.domain;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDateTime;

@Entity
public class Gift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User sender;

    @ManyToOne
    private User receiver;

    @ManyToOne
    private CollectedSticker sticker;

    @CreatedDate
    @Column(updatable = false, nullable = false)
    private LocalDateTime giftDate;

    public Gift(){
    }

    public Gift(User sender, User receiver, CollectedSticker sticker) {
        this.sender = sender;
        this.receiver = receiver;
        this.sticker = sticker;
        this.giftDate = LocalDateTime.now();
    }

}
