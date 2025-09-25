package com.tecnocampus.stickercollectionapp.persistence;

import com.tecnocampus.stickercollectionapp.application.dto.details.DirectMessageDetails;
import com.tecnocampus.stickercollectionapp.domain.DirectMessage;
import com.tecnocampus.stickercollectionapp.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DirectMessageRepository extends JpaRepository<DirectMessage, Long> {


    //AND (m.oneTime = false OR m.read = false) for remove the onetimes
    /*@Query("""
            SELECT new com.tecnocampus.stickercollectionapp.application.dto.details.DirectMessageDetails(m.sentDate,m.sender.name, m.content, m.read)
            FROM DirectMessage m
            WHERE (m.sender = :sender AND m.receiver = :receiver)
            OR (m.sender = :receiver AND m.receiver = :sender)
            (m.oneTime = false OR m.read = false) //DONE
            ORDER BY m.sentDate ASC
            """)
    List<DirectMessageDetails> findBySenderAndReceiverOrderByDateSentAsc(User sender, User receiver);*/

    @Query("""
    SELECT new com.tecnocampus.stickercollectionapp.application.dto.details.DirectMessageDetails(
        m.dateSent, 
        m.sender.email, 
        CASE 
            WHEN m.oneTime = true AND m.read = true THEN 'SYSTEM: You opened this one-time message!' 
            ELSE m.content 
        END, 
        m.read
    )
    FROM DirectMessage m
    WHERE 
        ((m.sender = :sender AND m.receiver = :receiver)
        OR
        (m.sender = :receiver AND m.receiver = :sender))
    ORDER BY m.dateSent ASC
""")
    List<DirectMessageDetails> findBySenderAndReceiverOrderByDateSentAsc(User sender, User receiver);




    @Query("""
            SELECT m FROM DirectMessage m
            WHERE m.id = :messageId
            """)
    Optional<DirectMessage> findDirectMessageById(Long messageId);
}
