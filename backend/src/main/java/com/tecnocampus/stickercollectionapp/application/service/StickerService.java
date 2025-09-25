package com.tecnocampus.stickercollectionapp.application.service;

import com.tecnocampus.stickercollectionapp.application.dto.StickerDTO;
import com.tecnocampus.stickercollectionapp.application.dto.StickerIdDTO;
import com.tecnocampus.stickercollectionapp.application.dto.details.*;
import com.tecnocampus.stickercollectionapp.application.exceptions.CompletedCollectionException;
import com.tecnocampus.stickercollectionapp.application.exceptions.InvalidParamsException;
import com.tecnocampus.stickercollectionapp.application.exceptions.NotFoundException;
import com.tecnocampus.stickercollectionapp.domain.*;
import com.tecnocampus.stickercollectionapp.domain.IDs.CollectionId;
import com.tecnocampus.stickercollectionapp.domain.IDs.SectionId;
import com.tecnocampus.stickercollectionapp.persistence.*;
import com.tecnocampus.stickercollectionapp.util.ServiceHelper;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StickerService {

    private final StickerRepository stickerRepository;
    private final SectionRepository sectionRepository;
    private final UserRepository userRepository;
    private final CollectedStickerRepository collectedStickerRepository;
    private final CollectionRepository collectionRepository;
    private final AlbumRepository albumRepository;
    private final ServiceHelper helper;
    private final AlbumService albumService;
    private final AchievementRepository achievementRepository;

    public StickerService(StickerRepository stickerRepository, SectionRepository sectionRepository,
                          UserRepository userRepository, CollectedStickerRepository collectedStickerRepository,
                          CollectionRepository collectionRepository, AlbumRepository albumRepository, ServiceHelper serviceHelper, AlbumService albumService, AchievementRepository achievementRepository) {
        this.stickerRepository = stickerRepository;
        this.sectionRepository = sectionRepository;
        this.userRepository = userRepository;
        this.collectedStickerRepository = collectedStickerRepository;
        this.collectionRepository = collectionRepository;
        this.albumRepository = albumRepository;
        this.helper = serviceHelper;
        this.albumService = albumService;
        this.achievementRepository = achievementRepository;
    }

    @Transactional
    public StickerDTO createSticker(StickerDTO stickerData, Long album_id, int sectionNumber) throws NotFoundException, InvalidParamsException {

        String title = stickerData.title();
        String desc = stickerData.description();
        String img = stickerData.image();
        StickerType type;

        try {
            type = StickerType.valueOf(stickerData.type());
        } catch (IllegalArgumentException e) {
            throw new InvalidParamsException("Invalid sticker type. Valid values are: " + StickerType.valueList());
        }

        SectionId sectionId = new SectionId(album_id, sectionNumber);
        Section section = helper.findEntityOrThrow(sectionId, sectionRepository, "Section");

        Sticker sticker = new Sticker(title, desc, img, type, section);
        stickerRepository.save(sticker);
        return new StickerDTO(sticker);
    }

    public List<CollectionDetails> getStickersFromUser(String userEmail) throws NotFoundException {
        User user = helper.findEntityOrThrow(userEmail, userRepository, "User");
        List<Collection> collections = collectionRepository.findCollectionsByUser(user);
        return collections.stream().map(this::getCollectedStickersByCollection).toList();
    }

    public AlbumDetails getMissingStickersByCollection(String userEmail, Long albumId) throws NotFoundException, CompletedCollectionException {
        Album album = helper.findEntityOrThrow(albumId, albumRepository, "Album");
        User user = helper.findEntityOrThrow(userEmail, userRepository, "User");
        CollectionId collectionId = new CollectionId(albumId, userEmail);
        helper.findEntityOrThrow(collectionId, collectionRepository, "Collection");
        AlbumDetails albumDetails = new AlbumDetails(album,
                album.getSectionList().stream()
                        .map(section -> new SectionDetails(section, stickerRepository.findMissingStickersByUserAndAlbumAndSection(user,album,section))
                        ).toList().stream().filter(sectionDetails -> !sectionDetails.stickerList().isEmpty()).toList());
        if(albumDetails.sectionList().isEmpty()) {
            throw new CompletedCollectionException("You have all stickers from this album");
        }
        return albumDetails;
    }

    public CollectionDetails getCollectedStickersByCollection(String userEmail, Long albumId) throws NotFoundException {
        helper.findEntityOrThrow(albumId, albumRepository, "Album");
        helper.findEntityOrThrow(userEmail, userRepository, "User");
        CollectionId collectionId = new CollectionId(albumId, userEmail);
        Collection collection = helper.findEntityOrThrow(collectionId, collectionRepository, "Collection");
        return this.getCollectedStickersByCollection(collection);
    }

    private CollectionDetails getCollectedStickersByCollection(Collection collection) {
        return new CollectionDetails(collection,
                collection.getAlbum().getSectionList().stream()
                        .map(section -> new CollectedSectionDetails(section, stickerRepository.findCollectedStickersByUserAndAlbumAndSection(collection.getUser(), collection.getAlbum(), section))).toList(),
                achievementRepository.findByCollection(collection).isPresent());
    }

    @Transactional
    public CollectedStickerDetails addStickerToCollection(String userEmail, StickerIdDTO stickerData) throws NotFoundException {
        CollectionId collectionId = new CollectionId(stickerData.albumId(), userEmail);
        Collection collection = helper.findEntityOrThrow(collectionId, collectionRepository, "Collection");
        Sticker sticker = albumService.findStickerByAbsoluteNumberOrSectionNumber(stickerData, collection.getAlbum());
        CollectedSticker collectedSticker = new CollectedSticker(collection, sticker);
        collectedStickerRepository.save(collectedSticker);
        checkIfUserCompletedCollection(collection);
        int count = collectedStickerRepository.findCountByCollectionAndSticker(collection, sticker);
        if(count == 1) {
            collectedSticker.block(); // Block the sticker if it is the first one of the same type
        }
        return new CollectedStickerDetails(sticker, collectedStickerRepository.findCountByCollectionAndSticker(collection, sticker));
    }

    public void checkIfUserCompletedCollection(Collection collection) {
        try{
            getMissingStickersByCollection(collection.getUser().getEmail(), collection.getAlbum().getId());
        } catch (CompletedCollectionException e) {
            try{
                achievementRepository.findByCollection(collection).orElseThrow(NotFoundException::new);
            }catch (NotFoundException ex) { // If the achievement does not exist, create it
                achievementRepository.save(new Achievement(collection));
            }
        } catch (NotFoundException _) {
        }
    }

}
