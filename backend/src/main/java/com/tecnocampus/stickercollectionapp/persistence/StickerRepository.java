package com.tecnocampus.stickercollectionapp.persistence;

import com.tecnocampus.stickercollectionapp.application.dto.details.CollectedStickerDetails;
import com.tecnocampus.stickercollectionapp.application.dto.details.StickerDetails;
import com.tecnocampus.stickercollectionapp.domain.*;
import com.tecnocampus.stickercollectionapp.domain.IDs.StickerId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface StickerRepository extends JpaRepository<Sticker, StickerId> {

    @Query("""
        SELECT new com.tecnocampus.stickercollectionapp.application.dto.details.CollectedStickerDetails(s, count(distinct cs.id))
        FROM Sticker s
        LEFT JOIN CollectedSticker cs
        ON s.id = cs.sticker.id AND cs.collection.user = :user AND cs.collection.album = :album
        WHERE cs is not null
        GROUP BY s
        HAVING s.section.album = :album AND s.section = :section
    """)
    List<CollectedStickerDetails> findCollectedStickersByUserAndAlbumAndSection(User user, Album album, Section section);

    @Query("""
        SELECT new com.tecnocampus.stickercollectionapp.application.dto.details.CollectedStickerDetails(s, COUNT(DISTINCT cs.id))
        FROM Sticker s
        LEFT JOIN CollectedSticker cs
        ON s.id = cs.sticker.id
        AND cs.collection.user = :user
        AND cs.collection.album = :album
        WHERE s.section.album = :album
        AND s.section = :section
        GROUP BY s
    """)
    List<CollectedStickerDetails> findSectionInformationByUserAndAlbumAndSection(User user, Album album, Section section);

    @Query("""
        SELECT new com.tecnocampus.stickercollectionapp.application.dto.details.StickerDetails(s)
        FROM Sticker s
        LEFT JOIN CollectedSticker cs
        ON s.id = cs.sticker.id
        AND cs.collection.user = :user
        AND cs.collection.album = :album
        WHERE cs IS NULL
        AND s.section.album = :album
        AND s.section = :section
        """)
    List<StickerDetails> findMissingStickersByUserAndAlbumAndSection(User user, Album album, Section section);

    @Query("""
            SELECT new com.tecnocampus.stickercollectionapp.application.dto.details.CollectedStickerDetails(cs.sticker, COUNT(DISTINCT cs.id))
            FROM CollectedSticker cs
            JOIN Sticker s ON cs.sticker = s
            LEFT JOIN CollectedSticker cs2\s
                ON s.id = cs2.sticker.id
                AND cs2.collection.user = :user
                AND cs2.collection.album = :album
            WHERE cs.collection.user = :client
              AND cs.collection.album = :album
              AND cs.sticker.section = :section
              AND s.section.album = :album
              AND s.section = :section
              AND cs2.id IS NULL
            GROUP BY cs.sticker
            HAVING COUNT(DISTINCT cs.id) > 1
        """)
    List<CollectedStickerDetails> findStickersThatClientHasButUserDoesNotByAlbumAndSection(User user, User client, Album album, Section section);

    @Query("""
        SELECT s
        FROM Sticker s
        WHERE s.section.album = :album
        ORDER BY s.section.id.sectionNumber, s.id.stickerNumber
    """)
    List<Sticker> findStickersByAlbum(Album album);

    @Query("""
        SELECT s
        FROM Sticker s
        WHERE s.section.album = :album
        AND s.section = :section
        ORDER BY s.id.stickerNumber
    """)
    List<Sticker> findStickersByAlbumAndSection(Album album, Section section);
}
