package com.tecnocampus.stickercollectionapp.persistence;

import com.tecnocampus.stickercollectionapp.application.dto.UserDTO;
import com.tecnocampus.stickercollectionapp.application.dto.views.UserLeaderboardView;
import com.tecnocampus.stickercollectionapp.application.dto.views.UserView;
import com.tecnocampus.stickercollectionapp.domain.*;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface UserRepository extends JpaRepository<User, String> {

    @Query("""
            SELECT u
            FROM User u
            ORDER BY u.secondName
        """)
    List<UserDTO> findAllByOrderBySecondName();

    @Query("""
            SELECT u
            FROM User u
            WHERE u.dateOfRegistration > ?1
            ORDER BY u.secondName
        """)
    List<UserDTO> findAllByDateOfRegistrationAfterOrderBySecondName(LocalDate date);

    @Query("""
            SELECT u FROM User u JOIN u.forums f WHERE f = ?1
        """)
    List<UserView> listUsersByForum(Forum forum);

    @Query("""
        SELECT user
        FROM
            (SELECT cs.collection.user as user
            FROM CollectedSticker cs
            WHERE cs.sticker IN (
                SELECT s
                FROM Sticker s
                LEFT JOIN CollectedSticker csInner
                ON s = csInner.sticker AND csInner.collection.user = :user
                RIGHT JOIN Collection c
                ON s.section.album = c.album AND c.user = :user
                WHERE csInner IS NULL
            )
            AND cs.collection.user != :user
            GROUP BY cs.collection.user, cs.sticker
            HAVING COUNT(*) > 1)
        GROUP BY user
        ORDER BY count(*) desc
        """)
    List<User> findExchangeRecommendations(User user, Pageable pageable);

    // List of users ordered by the number of messages sent
    @Query("""
            SELECT NEW com.tecnocampus.stickercollectionapp.application.dto.views.UserLeaderboardView(
                        u.email,
                        CAST((COALESCE(fms.forum_msg_count, 0) + COALESCE(dms.direct_msg_count, 0)) AS long))
            FROM
                User u
            LEFT JOIN
                (SELECT fm.sender AS forum_sender, COUNT(*) AS forum_msg_count
                 FROM ForumMessage fm
                 GROUP BY fm.sender) AS fms
                ON u.email = fms.forum_sender.email
            LEFT JOIN
                (SELECT dm.sender AS dm_sender, COUNT(*) AS direct_msg_count
                 FROM DirectMessage dm
                 GROUP BY dm.sender) AS dms
                ON u.email = dms.dm_sender.email
            ORDER BY
                COALESCE(fms.forum_msg_count, 0) + COALESCE(dms.direct_msg_count, 0) DESC
        """)
    List<UserLeaderboardView> listByMessagesSent();
}
