package com.tecnocampus.stickercollectionapp.application.dto.details;

import com.tecnocampus.stickercollectionapp.domain.Collection;

import java.time.LocalDate;
import java.util.List;

public record CollectionDetails(String name, LocalDate beginningDate, LocalDate endDate, List<CollectedSectionDetails> sectionDetailsList, boolean completed) {
    public CollectionDetails(Collection collection, List<CollectedSectionDetails> sectionDetailsList, boolean completed) {
        this(collection.getAlbum().getName(), collection.getAlbum().getBeginningDate(), collection.getAlbum().getEndingDate(), sectionDetailsList,
                completed);
    }
}
