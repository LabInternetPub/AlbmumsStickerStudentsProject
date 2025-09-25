package com.tecnocampus.stickercollectionapp.persistence;

import com.tecnocampus.stickercollectionapp.application.dto.details.ForumMessageDetails;
import com.tecnocampus.stickercollectionapp.domain.*;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ForumMessageRepository extends JpaRepository<ForumMessage, Long> {

    @Query("""
            SELECT new com.tecnocampus.stickercollectionapp.application.dto.details.ForumMessageDetails(m.dateSent,m.sender.email, m.content, (:user MEMBER OF m.readBy))
            FROM ForumMessage m
            WHERE m.receiver = :forum
            AND m.dateSent >= :fromDate
            ORDER BY m.dateSent ASC
            """)
    List<ForumMessageDetails> findByForumAndDateSentAfterOrderByDateSentAsc(Forum forum, LocalDateTime fromDate, User user);

    @Query("""
            SELECT m
            FROM ForumMessage m
            WHERE m.id = :messageId
            """)
    Optional<ForumMessage> findForumMessageById(Long messageId);

}
