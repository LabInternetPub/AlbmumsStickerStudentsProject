package com.tecnocampus.stickercollectionapp.persistence;

import com.tecnocampus.stickercollectionapp.application.dto.details.CollectedStickerDetails;
import com.tecnocampus.stickercollectionapp.domain.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CollectedStickerRepository extends JpaRepository<CollectedSticker, Long> {

    @Query("""
        SELECT new com.tecnocampus.stickercollectionapp.application.dto.details.CollectedStickerDetails(cs.sticker, count(cs))
        FROM CollectedSticker cs
        WHERE cs.collection.user = :user GROUP BY cs.sticker
        ORDER BY cs.sticker.section.album.id, cs.sticker.section.id.sectionNumber, cs.sticker.id.stickerNumber asc
    """)
    List<CollectedStickerDetails> getUserStickersDetails(User user);

    @Query("SELECT count(cs) FROM CollectedSticker cs WHERE cs.collection = :collection AND cs.sticker = :sticker")
    int findCountByCollectionAndSticker(Collection collection, Sticker sticker);

    Optional<CollectedSticker> findByIdAndCollectionUser(Long collectedStickerId, User sender);


    @Query("""
            SELECT cs.collection.user
            FROM CollectedSticker cs
            WHERE cs.sticker = :sticker
            GROUP BY cs.collection.user
            HAVING COUNT(cs) > 1
            order by COUNT(cs) desc
        """)
    List<User> findUsersThatHaveASpareOfTheSticker(Sticker sticker);

    @Query("""
        SELECT cs
        FROM CollectedSticker cs
        WHERE cs.collection.user = :user
        AND cs.sticker = :sticker
        AND cs.blocked = false
        AND cs.id = (
            SELECT MAX(csInner.id)
            FROM CollectedSticker csInner
            WHERE csInner.collection.user = :user
            AND csInner.sticker = :sticker
            AND csInner.blocked = false
        )
    """)
    Optional<CollectedSticker> findFirstByStickerAndCollection_UserAndBlockedIsFalse(Sticker sticker, User user);


    @Query("""
SELECT cs
        FROM CollectedSticker cs
        WHERE cs.id IN (
            SELECT MIN(csInner.id)
            FROM CollectedSticker csInner
            WHERE csInner.collection.user = :initiator
            AND csInner.collection.album = :album
            AND csInner.sticker IN (
                SELECT s
                FROM Sticker s
                LEFT JOIN CollectedSticker csSub
                ON s = csSub.sticker AND csSub.collection.user = :receiver
                RIGHT JOIN Collection c
                ON s.section.album = :album AND c.user = :receiver
                WHERE csSub IS NULL
            )
            AND csInner.blocked = false
            GROUP BY csInner.sticker
            HAVING COUNT(csInner) > 1
        )
        """)
    List<CollectedSticker> findALlMissingStickers(User initiator, User receiver, Album album);
}
