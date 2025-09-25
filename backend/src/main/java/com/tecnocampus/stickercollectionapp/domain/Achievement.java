package com.tecnocampus.stickercollectionapp.domain;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class Achievement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Collection collection;

    @CreatedDate
    private LocalDateTime completedAt;

    public Achievement() {
    }

    public Achievement(Collection collection) {
        this.collection = collection;
        this.completedAt = LocalDateTime.now();
    }

    public Collection getCollection() {
        return collection;
    }

    public LocalDateTime getCompletionDate() {
        return completedAt;
    }
}
