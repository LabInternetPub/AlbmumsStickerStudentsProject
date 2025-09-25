package com.tecnocampus.stickercollectionapp.application.mapper;

import com.tecnocampus.stickercollectionapp.application.dto.*;
import com.tecnocampus.stickercollectionapp.application.dto.details.*;
import com.tecnocampus.stickercollectionapp.application.dto.views.AlbumView;
import com.tecnocampus.stickercollectionapp.application.dto.views.SectionView;
import com.tecnocampus.stickercollectionapp.domain.*;

public class MapperHelper {

    public static UserDTO mapUserToDTO(User user) {
        return new UserDTO(user.getName(), user.getSecondName(), user.getEmail(), user.getDateOfBirth(), user.getDateOfRegistration(), user.getRole(), user.getBalance());
    }

    public static AlbumView mapAlbumToView(Album album) {
        return new AlbumView(album.getName(), album.getBeginningDate(), album.getEndingDate(), album.getSectionList().stream().map(MapperHelper::mapSectionToView).toList(), album.isPublic());
    }

    public static SectionView mapSectionToView(Section section) {

        return new SectionView(section.getName(), section.getDescription(), section.getNumberOfStickers());
    }

    public static AlbumDetails mapAlbumToDetails(Album album) {
        return new AlbumDetails(album.getName(), album.getBeginningDate(), album.getEndingDate(), album.getSectionList().stream().map(MapperHelper::mapSectionToDetails).toList());
    }

    public static SectionDetails mapSectionToDetails(Section section) {
        return new SectionDetails(section.getSectionNumber(), section.getName(), section.getDescription(), section.getStickerList().stream().map(MapperHelper::mapStickerToDetails).toList());
    }

    public static StickerDetails mapStickerToDetails(Sticker sticker) {
        return new StickerDetails(sticker.getStickerNumber(), sticker.getTitle(), sticker.getDescription(), sticker.getImage(), sticker.getType());
    }

}
