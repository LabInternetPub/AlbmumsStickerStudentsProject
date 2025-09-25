package com.tecnocampus.stickercollectionapp.persistence;

import com.tecnocampus.stickercollectionapp.application.dto.details.CollectedSectionDetails;
import com.tecnocampus.stickercollectionapp.domain.Collection;
import com.tecnocampus.stickercollectionapp.domain.IDs.SectionId;
import com.tecnocampus.stickercollectionapp.domain.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SectionRepository extends JpaRepository<Section, SectionId> {


    @Query("""
        SELECT new com.tecnocampus.stickercollectionapp.application.dto.details.CollectedSectionDetails(s,(
            SELECT new com.tecnocampus.stickercollectionapp.application.dto.details.CollectedStickerDetails(st, count(cs))
            FROM Sticker st
            LEFT JOIN CollectedSticker cs ON st = cs.sticker AND cs.collection = ?1
            WHERE st.section = s
            GROUP BY st
        ))
        FROM Section s
        WHERE s.album = :#{#collection.album}
    """)
    List<CollectedSectionDetails> findDetailsByCollection(Collection collection);

}
