package com.tecnocampus.stickercollectionapp.persistence;


import com.tecnocampus.stickercollectionapp.domain.Album;
import com.tecnocampus.stickercollectionapp.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AlbumRepository extends JpaRepository<Album, Long> {


    @Query("""
        SELECT a
        FROM Album a
        WHERE a.isPublic = true
        AND a.beginningDate <= CURRENT_DATE
        AND a.endingDate >= CURRENT_DATE
    """)
    List<Album> findAllPublicAndAvailable();

    @Query("""
            SELECT a
            FROM Collection c
            JOIN c.album a
            WHERE c.user = :user
        """)
    List<Album> findAllAlbumsFollowedByUser(User user);

}
