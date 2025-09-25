package com.tecnocampus.stickercollectionapp.persistence;

import com.tecnocampus.stickercollectionapp.domain.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    @Query("""
        SELECT s
        FROM Transaction s
        WHERE s.collectedSticker.collection.album.id = ?1
        ORDER BY s.price ASC, s.collectedSticker.sticker.id.stickerNumber,
        s.collectedSticker.sticker.id.sectionId.sectionNumber, s.collectedSticker.sticker.id.sectionId.albumId
    """)
    List<Transaction> findByAlbumId(Long albumId);

}