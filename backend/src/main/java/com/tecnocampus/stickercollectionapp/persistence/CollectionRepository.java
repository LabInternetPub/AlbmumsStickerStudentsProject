package com.tecnocampus.stickercollectionapp.persistence;

import com.tecnocampus.stickercollectionapp.domain.Album;
import com.tecnocampus.stickercollectionapp.domain.Collection;
import com.tecnocampus.stickercollectionapp.domain.IDs.CollectionId;
import com.tecnocampus.stickercollectionapp.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CollectionRepository extends JpaRepository<Collection, CollectionId> {

    @Query("""
                SELECT c
                FROM Collection c
                WHERE c.user.email = ?1 AND c.album.endingDate < CURRENT_DATE
                ORDER BY c.album.endingDate ASC
            """)
    List<Collection> findAllByUserEmailAndClosedOrderByAlbumEndingDateAsc(String user_email);

    @Query("""
        SELECT c FROM Collection c
        WHERE c.user.email = ?1 AND c.album.endingDate >= CURRENT_DATE
        ORDER BY c.album.endingDate ASC
    """)
    List<Collection> findAllByUserEmailAndOpenOrderByAlbumEndingDateAsc(String user_email);

    @Query("""
        SELECT c.user
        FROM Collection c
        WHERE c.album = ?1
    """)
    List<User> findAllUsersByAlbum(Album album);

    @Query("""
        SELECT DISTINCT c1
        FROM Collection c1
        JOIN Collection c2 ON c1.album = c2.album
        WHERE c1.user = :client AND c2.user = :user
    """)
    List<Collection> findCommonCollectionsByUsers(User client, User user);

    @Query("""
        SELECT c
        FROM Collection c
        WHERE c.user = ?1
        ORDER BY c.album.endingDate ASC
    """)
    List<Collection> findCollectionsByUser(User user);
}
