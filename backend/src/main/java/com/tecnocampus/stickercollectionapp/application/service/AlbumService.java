package com.tecnocampus.stickercollectionapp.application.service;

import com.tecnocampus.stickercollectionapp.application.dto.*;
import com.tecnocampus.stickercollectionapp.application.dto.details.AlbumDetails;
import com.tecnocampus.stickercollectionapp.application.dto.details.SectionDetails;
import com.tecnocampus.stickercollectionapp.application.dto.details.StickerDetails;
import com.tecnocampus.stickercollectionapp.application.dto.views.AlbumView;
import com.tecnocampus.stickercollectionapp.application.dto.views.StickerView;
import com.tecnocampus.stickercollectionapp.application.exceptions.InvalidParamsException;
import com.tecnocampus.stickercollectionapp.application.exceptions.NotFoundException;
import com.tecnocampus.stickercollectionapp.application.mapper.MapperHelper;
import com.tecnocampus.stickercollectionapp.domain.*;

import com.tecnocampus.stickercollectionapp.domain.IDs.StickerId;
import com.tecnocampus.stickercollectionapp.persistence.*;
import com.tecnocampus.stickercollectionapp.util.ServiceHelper;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AlbumService {

    private final AlbumRepository albumRepository;
    private final UserRepository userRepository;
    private final ForumRepository forumRepository;
    private final StickerRepository stickerRepository;
    private final ServiceHelper helper;


    public AlbumService(AlbumRepository albumRepository, UserRepository userRepository,
                        ForumRepository forumRepository, StickerRepository stickerRepository, ServiceHelper helper) {
        this.albumRepository = albumRepository;
        this.userRepository = userRepository;
        this.forumRepository = forumRepository;
        this.stickerRepository = stickerRepository;
        this.helper = helper;
    }

    @Transactional
    public AlbumView createAlbum(AlbumDTO albumData, String editorEmail) throws NotFoundException, InvalidParamsException {
        String name, userId;
        LocalDate endDate;
        try {
            name = albumData.name();
            endDate = albumData.endDate();
            userId = editorEmail;
            if(endDate.isBefore(LocalDate.now()))
                throw new InvalidParamsException("Ending date must be in the future");
        } catch (Exception e) {
            throw new InvalidParamsException("Invalid parameters");
        }
        User user = userRepository.findById(userId).orElseThrow(NotFoundException::new);
        Album album = new Album(name, endDate, user);
        albumRepository.save(album);
        forumRepository.save(new Forum(album));
        return MapperHelper.mapAlbumToView(album);
    }

    @Transactional
    public AlbumView addSectionToAlbum(Long album_id, SectionDTO sectionData) throws NotFoundException {
        Album album = helper.findEntityOrThrow(album_id, albumRepository, "Album");
        album.addSection(new Section(sectionData.name(), sectionData.description(), album));
        return new AlbumView(album);
    }

    public List<AlbumView> getAlbumsWithSections() {
        return albumRepository.findAll().stream().map(AlbumView::new).toList();
    }

    public List<AlbumView> findAllPublicAndAvailable() {
        return albumRepository.findAllPublicAndAvailable().stream().map(AlbumView::new).toList();
    }

    public AlbumDetails getAlbumDetails(Long album_id) throws NotFoundException {
        Album album = helper.findEntityOrThrow(album_id, albumRepository, "Album");
        return MapperHelper.mapAlbumToDetails(album);
    }

    public SectionDetails getSection(Long album_id, Integer sectionNumber) throws NotFoundException {
        Album album = helper.findEntityOrThrow(album_id, albumRepository, "Album");
        try{
            return new SectionDetails(album.getSection(sectionNumber),
                    stickerRepository.findStickersByAlbumAndSection(album,
                            album.getSection(sectionNumber)).stream().map(StickerDetails::new).toList());
        } catch (InvalidParamsException e) {
            throw new RuntimeException(e);
        }
    }

    public StickerView getSticker(StickerIdDTO stickerIdDTO) throws Exception {
        Album album = helper.findEntityOrThrow(stickerIdDTO.albumId(), albumRepository, "Album");
        Sticker sticker = findStickerByAbsoluteNumberOrSectionNumber(stickerIdDTO, album);
        return new StickerView(sticker);
    }

    public Sticker findStickerByAbsoluteNumberOrSectionNumber(StickerIdDTO stickerIdDTO, Album album) throws NotFoundException {
        if(stickerIdDTO.sectionNumber() == null)
            try{
                return stickerRepository.findStickersByAlbum(album).get(stickerIdDTO.stickerNumber()-1);
            } catch (IndexOutOfBoundsException e) {
                throw new NotFoundException("Sticker not found");
            }
        else {
            StickerId stickerId = new StickerId(stickerIdDTO);
            return helper.findEntityOrThrow(stickerId, stickerRepository, "Sticker");
        }
    }

    public List<AlbumDetails> getAlbumsWithSectionsAndStickers() {
        return albumRepository.findAll().stream().map(album -> new AlbumDetails(album,
                album.getSectionList().stream().map(
                        section -> new SectionDetails(
                                section,
                                stickerRepository.findStickersByAlbumAndSection(album, section).stream()
                                        .map(StickerDetails::new)
                                        .toList()))
                        .toList()))
                .toList();
    }
}

