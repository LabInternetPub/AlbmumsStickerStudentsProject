package com.tecnocampus.stickercollectionapp.application.dto.details;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonAppend;
import com.tecnocampus.stickercollectionapp.domain.Album;

import java.time.LocalDate;
import java.util.List;

public record AlbumDetails(String name, LocalDate beginningDate, LocalDate endDate, List<SectionDetails> sectionList) {

    public AlbumDetails(Album album, List<SectionDetails> sectionList) {
        this(album.getName(), album.getBeginningDate(), album.getEndingDate(), sectionList);
    }
}
