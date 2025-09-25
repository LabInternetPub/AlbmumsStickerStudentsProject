package com.tecnocampus.stickercollectionapp.persistence;

import com.tecnocampus.stickercollectionapp.application.dto.views.ForumLeaderboardView;
import com.tecnocampus.stickercollectionapp.domain.Forum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ForumRepository extends JpaRepository<Forum, Integer> {

    // List of forums ordered by the number of messages sent
    @Query("""
    SELECT NEW com.tecnocampus.stickercollectionapp.application.dto.views.ForumLeaderboardView( 
        f.id,
        f.album.name,
        COALESCE(COUNT(fm), 0)
    )
    FROM Forum f
    LEFT JOIN ForumMessage fm ON f.id = fm.receiver.id
    GROUP BY f.id
    ORDER BY COALESCE(COUNT(fm), 0) DESC
""")
    List<ForumLeaderboardView> listByMessagesSent();


}
