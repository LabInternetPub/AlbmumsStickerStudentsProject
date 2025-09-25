package com.tecnocampus.stickercollectionapp.application.dto.views;

import com.tecnocampus.stickercollectionapp.domain.Album;

import java.time.LocalDate;
import java.util.List;

public record AlbumView(String name, LocalDate beginningDate, LocalDate endDate, List<SectionView> sectionList, Boolean isPublic) {
    public AlbumView {
        if (beginningDate == null) {
            beginningDate = LocalDate.now();
        }
        if(isPublic == null) { // Album is public by default
            isPublic = true;
        }
    }

    public AlbumView(String name, LocalDate beginningDate, LocalDate endDate, List<SectionView> sectionList){
        this(name, beginningDate, endDate, sectionList, null);
    }

    public AlbumView(Album album) {
        this(
                album.getName(),
                album.getBeginningDate(),
                album.getEndingDate(),
                album.getSectionList().stream().map(SectionView::new).toList(),
                album.isPublic()
        );
    }
}