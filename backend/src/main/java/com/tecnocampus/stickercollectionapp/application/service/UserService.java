package com.tecnocampus.stickercollectionapp.application.service;


import com.tecnocampus.stickercollectionapp.application.dto.*;
import com.tecnocampus.stickercollectionapp.application.dto.views.*;
import com.tecnocampus.stickercollectionapp.application.dto.DirectMessageSendDTO;
import com.tecnocampus.stickercollectionapp.application.dto.details.CollectedSectionDetails;
import com.tecnocampus.stickercollectionapp.application.dto.details.DirectMessageDetails;
import com.tecnocampus.stickercollectionapp.application.dto.views.AlbumView;
import com.tecnocampus.stickercollectionapp.application.dto.UserDTO;
import com.tecnocampus.stickercollectionapp.application.dto.details.CollectionDetails;
import com.tecnocampus.stickercollectionapp.application.dto.views.UserLeaderboardView;
import com.tecnocampus.stickercollectionapp.application.dto.views.UserView;
import com.tecnocampus.stickercollectionapp.application.exceptions.*;
import com.tecnocampus.stickercollectionapp.application.mapper.MapperHelper;
import com.tecnocampus.stickercollectionapp.domain.*;
import com.tecnocampus.stickercollectionapp.domain.IDs.BanId;
import com.tecnocampus.stickercollectionapp.domain.IDs.CollectionId;
import com.tecnocampus.stickercollectionapp.domain.IDs.SectionId;
import com.tecnocampus.stickercollectionapp.domain.IDs.StickerId;
import com.tecnocampus.stickercollectionapp.persistence.*;

import com.tecnocampus.stickercollectionapp.util.ServiceHelper;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final AlbumRepository albumRepository;
    private final CollectionRepository collectionRepository;
    private final ForumRepository forumRepository;
    private final ForumService forumService;
    private final ForumMessageRepository forumMessageRepository;
    private final DirectMessageRepository directMessageRepository;
    private final SectionRepository sectionRepository;
    private final StickerRepository stickerRepository;
    private final CollectedStickerRepository collectedStickerRepository;
    private final GiftRepository giftRepository;
    private final BanRepository banRepository;
    private final ServiceHelper helper;
    private final StickerService stickerService;
    private final AchievementRepository achievementRepository;

    public UserService(UserRepository userRepository, AlbumRepository albumRepository,
                       CollectionRepository albumCollectionRepository,
                       ForumRepository forumRepository, ForumService forumService,
                       ForumMessageRepository forumMessageRepository, DirectMessageRepository directMessageRepository,
                       SectionRepository sectionRepository, StickerRepository stickerRepository,
                       CollectedStickerRepository collectedStickerRepository, GiftRepository giftRepository,
                       BanRepository banRepository, ServiceHelper helper, StickerService stickerService, AchievementRepository achievementRepository) {
        this.userRepository = userRepository;
        this.albumRepository = albumRepository;
        this.collectionRepository = albumCollectionRepository;
        this.forumRepository = forumRepository;
        this.forumService = forumService;
        this.forumMessageRepository = forumMessageRepository;
        this.sectionRepository = sectionRepository;
        this.stickerRepository = stickerRepository;
        this.directMessageRepository = directMessageRepository;
        this.collectedStickerRepository = collectedStickerRepository;
        this.giftRepository = giftRepository;
        this.banRepository = banRepository;
        this.helper = helper;
        this.stickerService = stickerService;
        this.achievementRepository = achievementRepository;
    }

    public List<UserDTO> getAllUsers() {
        return userRepository.findAllByOrderBySecondName()
                .stream().toList();
    }

    @Transactional
    public UserDTO updateUser(String userEmail,UserDTO userDTO) throws NotFoundException {
        User user = helper.findEntityOrThrow(userEmail, userRepository, "User");
        user.UpdateUserData(userDTO);
        return MapperHelper.mapUserToDTO(user);
    }

    public List<UserDTO> getUsersRegisteredDuringTheLastPeriod(TimePeriodDTO timePeriodDTO) throws InvalidParamsException {
        int n = timePeriodDTO.quantity();
        if (n < 0)
            throw new InvalidParamsException("Invalid number of days");
        try {
            return switch (TimePeriod.valueOf(timePeriodDTO.timePeriod())) {
                case DAYS -> getUsersRegisteredAfterDate(LocalDate.now().minusDays(n));
                case WEEKS -> getUsersRegisteredAfterDate(LocalDate.now().minusDays(n * 7L));
                case MONTHS -> getUsersRegisteredAfterDate(LocalDate.now().minusMonths(n));
                case YEARS -> getUsersRegisteredAfterDate(LocalDate.now().minusYears(n));
            };
        } catch (IllegalArgumentException e) {
            throw new InvalidParamsException("Invalid time period");
        }
    }

    private List<UserDTO> getUsersRegisteredAfterDate(LocalDate date) {
        return userRepository.findAllByDateOfRegistrationAfterOrderBySecondName(date)
                .stream().toList();
    }

    @Transactional
    public UserDTO deleteUser(String email) throws NotFoundException {
        User user = helper.findEntityOrThrow(email, userRepository, "User");
        userRepository.delete(user);
        return MapperHelper.mapUserToDTO(user);
    }

    public AlbumView collectAlbum(String userId, Long album_id) throws NotFoundException, InvalidParamsException {
        User user = helper.findEntityOrThrow(userId, userRepository, "User");
        Album album = helper.findEntityOrThrow(album_id, albumRepository, "Album");
        CollectionId collectionId = new CollectionId(album_id, userId);
        try{
            helper.findEntityOrThrow(collectionId, collectionRepository, "Collection");
        }catch (NotFoundException e) { // If the collection does not exist, create it
            Collection collection = new Collection(album, user);
            collectionRepository.save(collection);
            return MapperHelper.mapAlbumToView(album);
        }
        throw new InvalidParamsException("User is already collecting the album");
    }

    public List<UserDTO> getUsersFollowingAlbum(Long album_id) throws NotFoundException {
        Album album = helper.findEntityOrThrow(album_id, albumRepository, "Album");
        return collectionRepository.findAllUsersByAlbum(album)
                .stream()
                .map(MapperHelper::mapUserToDTO)
                .toList();
    }

    public List<AlbumView> getCollectingAlbums(String userId) throws NotFoundException {
        User user = helper.findEntityOrThrow(userId, userRepository, "User");
        return collectionRepository.findAllByUserEmailAndOpenOrderByAlbumEndingDateAsc(user.getEmail()).stream()
                .map(Collection::getAlbum)
                .toList().stream().map(MapperHelper::mapAlbumToView).toList();
    }

    public List<CollectionDetails> getCollectedAlbums(String userId) throws Exception{
        User user = helper.findEntityOrThrow(userId, userRepository, "User");
        List<Collection> collections = collectionRepository.findAllByUserEmailAndClosedOrderByAlbumEndingDateAsc(user.getEmail());
        return getCollectionDetails(collections);
    }

    private List<CollectionDetails> getCollectionDetails(List<Collection> collections) {
        return collections.stream().map(collection ->
        {
            Album album = collection.getAlbum();
            List<CollectedSectionDetails> sectionDetailsList = sectionRepository.findDetailsByCollection(collection);
            boolean completed = achievementRepository.findByCollection(collection).isPresent();
            return new CollectionDetails(album.getName(), album.getBeginningDate(), album.getEndingDate(), sectionDetailsList, completed);
        }).toList();
    }

    public CollectionDetails getAlbumInformationForUser(String userId, Long albumId) throws NotFoundException {
       User user = helper.findEntityOrThrow(userId, userRepository, "User");
        Album album = helper.findEntityOrThrow(albumId, albumRepository, "Album");
        CollectionId collectionId = new CollectionId(albumId, userId);
        Collection collection = helper.findEntityOrThrow(collectionId, collectionRepository, "Collection");
        return new CollectionDetails(collection,
                album.getSectionList().stream()
                        .map(section -> new CollectedSectionDetails(section, stickerRepository.findSectionInformationByUserAndAlbumAndSection(user,album, section)))
                        .toList(),
                achievementRepository.findByCollection(collection).isPresent());
    }

    @Transactional
    public List<ForumView> registerToForum(Long forumId, String userEmail) throws  Exception {
        User user = helper.findEntityOrThrow(userEmail, userRepository, "User");
        Forum forum = helper.findEntityOrThrow(forumId.intValue(), forumRepository, "Forum");
        user.registerToForum(forum);
        return user.getForums().stream().map(ForumView::new).toList();
    }

    @Transactional
    public List<ForumView> unregisterFromForum(Long forumId, String userEmail) throws NotFoundException, UserRegistrationdException {
        User user = helper.findEntityOrThrow(userEmail, userRepository, "User");
        Forum forum = helper.findEntityOrThrow(forumId.intValue(), forumRepository, "Forum");
        user.unregisterFromForum(forum);
        return user.getForums().stream().map(ForumView::new).toList();
    }

    public List<UserView> getAllUsersFromForum(String userEmail, Long forumId) throws NotFoundException, UserRegistrationdException {
        User user = helper.findEntityOrThrow(userEmail, userRepository, "User");
        Forum forum = helper.findEntityOrThrow(forumId.intValue(), forumRepository, "Forum");
        if(user.checkIfRegisteredToForum(forum) || user.isAdmin())
            return forumService.getUsersFromForum(forum);
        throw new UserRegistrationdException("User is not registered to the forum");
    }

    @Transactional
    public void markForumMessageAsRead(String userEmail, Long messageId) throws NotFoundException, InvalidActionException {
        User user = helper.findEntityOrThrow(userEmail, userRepository, "User");
        ForumMessage message = helper.findEntityOrThrow(messageId, forumMessageRepository, "Forum message");
        Forum forum = helper.findEntityOrThrow(message.getReceiver().getId().intValue(), forumRepository, "Forum");
        if(!user.getForums().contains(forum))
            throw new InvalidActionException("User is not registered to the forum");
        message.readBy(user);
    }

    @Transactional
    public void markDirectMessageAsRead(String userEmail, Long messageId) throws NotFoundException, InvalidActionException {
        User user = helper.findEntityOrThrow(userEmail, userRepository, "User");
        DirectMessage message = helper.findEntityOrThrow(messageId, directMessageRepository, "Direct message");
        if(!user.equals(message.getReceiver()))
            throw new InvalidActionException("User is not the receiver of the message");
        message.setRead();
    }

    @Transactional
    public DirectMessageSendDTO sendMessage(String userEmail, String receiverEmail, String dm, boolean oneTime) throws NotFoundException, InvalidParamsException, InvalidActionException {
        User sender = helper.findEntityOrThrow(userEmail, userRepository, "Sender");
        User receiver = helper.findEntityOrThrow(receiverEmail, userRepository, "Receiver");
        if (userEmail.equals(receiverEmail)) {
            throw new InvalidParamsException("Sender and receiver are the same user");
        }
        if(sender.getForums().stream().noneMatch(receiver.getForums()::contains) && !sender.isAdmin()) {
            throw new InvalidParamsException("Sender and receiver are not in the same forum");
        }

        try{
            BanId banId = new BanId(sender.getEmail(), receiver.getEmail());
            helper.findEntityOrThrow(banId, banRepository, "Ban");
            throw new InvalidActionException("You have banned the receiver. Unban them to send messages");
        }
        catch (NotFoundException e) {
            try{
                BanId banId = new BanId(receiver.getEmail(), sender.getEmail());
                helper.findEntityOrThrow(banId, banRepository, "Ban");
                throw new InvalidActionException("You are banned from sending messages to this user");
            }
            catch (NotFoundException e2) {
                DirectMessage directMessage = new DirectMessage(sender, receiver, dm, oneTime);
                return new DirectMessageSendDTO(directMessageRepository.save(directMessage));
            }
        }
    }

    public List<DirectMessageDetails> getConversationWithUser(String senderEmail, String receiverEmail) throws NotFoundException {
        User sender = helper.findEntityOrThrow(senderEmail, userRepository, "Sender");
        User receiver = helper.findEntityOrThrow(receiverEmail, userRepository, "Receiver");
        return directMessageRepository.findBySenderAndReceiverOrderByDateSentAsc(sender, receiver);
    }

    @Transactional
    public ForumMessageView sendMessageToForum(String user_email, Long forumId, String content) throws Exception {
        return forumService.sendMessageToForum(forumId, user_email, content);
    }

    @Transactional
    public AlbumView toggleAlbumVisibility(String userEmail, Long albumId) throws NotFoundException, UnauthorizedActionException {
        Album album = helper.findEntityOrThrow(albumId, albumRepository, "Album");
        User user = helper.findEntityOrThrow(userEmail, userRepository, "User");
        if (album.isEditor(user) || user.isAdmin()) {
            album.toggleVisibility();
        } else {
            throw new UnauthorizedActionException("User is not the editor of the album");
        }
        return new AlbumView(album);
    }

    public Optional<Collection> getCollection(Album album, User buyer) {
        return collectionRepository.findById(new CollectionId(album.getId(), buyer.getEmail()));
    }

    @Transactional
    public Collection createCollection(Album album, User buyer) {
        Collection collection = new Collection(album, buyer);
        return collectionRepository.save(collection);
    }

    @Transactional
    public CollectedStickerView giveSticker(String senderEmail, GiftDTO giftDTO) throws NotFoundException, InvalidActionException {
        User sender = helper.findEntityOrThrow(senderEmail, userRepository, "Sender");
        User receiver = helper.findEntityOrThrow(giftDTO.receiverEmail(), userRepository, "Receiver");
        StickerId stickerId = new StickerId(giftDTO.stickerNumber(), new SectionId(giftDTO.albumId(), giftDTO.sectionNumber()));
        Sticker sticker = helper.findEntityOrThrow(stickerId, stickerRepository, "Sticker");
        CollectedSticker collectedSticker = collectedStickerRepository.findFirstByStickerAndCollection_UserAndBlockedIsFalse(sticker, sender).orElseThrow(() -> new NotFoundException("Sticker not found"));
        if (collectedSticker.isBlocked()) {
            throw new InvalidActionException("Sticker is being used in a transaction or trade");
        }
        Collection receiverCollection = this.getOrCreateCollection(receiver, collectedSticker.getCollection().getAlbum());
        collectedSticker.setCollection(receiverCollection);
        stickerService.checkIfUserCompletedCollection(receiverCollection);
        giftRepository.save(new Gift(sender, receiver, collectedSticker));
        return new CollectedStickerView(collectedSticker);
    }

    public List<UserWithStickersIHaveView> getUsersThatHaveASpareOfTheStickerIAmInterestedIn(String clientEmail, StickerIdDTO stickerIdDTO) throws NotFoundException {
        StickerId stickerId = new StickerId(stickerIdDTO);
        Sticker sticker = helper.findEntityOrThrow(stickerId, stickerRepository, "Sticker");
        User client = helper.findEntityOrThrow(clientEmail, userRepository, "Client");
        return getUsersThatHaveASpareOfTheStickerIAmInterestedIn(client, sticker);
    }

    public List<UserWithStickersIHaveView> getUsersThatHaveASpareOfTheStickerIAmInterestedIn(User client, Sticker sticker){
        return collectedStickerRepository.findUsersThatHaveASpareOfTheSticker(sticker).stream()
                .map(user -> new UserWithStickersIHaveView(new UserView(user), findCollectionDetails(user, client)))
                .toList();
    }

    public List<UserWithExchangeableStickersView> getRecommendations(String userEmail) throws NotFoundException {
        User client = helper.findEntityOrThrow(userEmail, userRepository, "User");
        Pageable pageable = PageRequest.of(0, 3);
        return userRepository.findExchangeRecommendations(client, pageable).stream()
                .map(user -> new UserWithExchangeableStickersView(new UserView(user), findCollectionDetails(client, user)))
                .toList();
    }

    private List<CollectionDetails> findCollectionDetails(User user, User client){
        return collectionRepository.findCommonCollectionsByUsers(client, user).stream()
                .map(c -> new CollectionDetails(c, c.getAlbum().getSectionList().stream()
                        .map(s -> new CollectedSectionDetails(s, stickerRepository.findStickersThatClientHasButUserDoesNotByAlbumAndSection(user, client, c.getAlbum(), s)))
                        .filter(s -> !s.stickerList().isEmpty())
                        .toList(),  // list of sections with exchangeable stickers
                        achievementRepository.findByCollection(c).isPresent()))
                .filter(c -> !c.sectionDetailsList().isEmpty()) // should never be empty because the collection has at least one section with exchangeable stickers
                .toList();
    }

    // As a user, I want a list of all users ordered by the number of messages
    //(direct and general) she sent to any of the forums so that I can know who
    //the most active users are.
    public List<UserLeaderboardView> getUsersOrderedByMessages() {
        return userRepository.listByMessagesSent();
    }

    @Transactional
    public BanView banUser(String userEmail, String targetEmail) throws InvalidActionException, NotFoundException {
        helper.findEntityOrThrow(userEmail, userRepository, "User");
        helper.findEntityOrThrow(targetEmail, userRepository, "Target");
        if(userEmail.equals(targetEmail))
            throw new InvalidActionException("You cannot ban yourself");
        try{
            BanId banId = new BanId(userEmail, targetEmail);
            helper.findEntityOrThrow(banId, banRepository, "Ban");
        } catch (NotFoundException e) {
            // If the ban does not exist, create it
            return new BanView(banRepository.save(new Ban(userEmail, targetEmail)));
        }
        throw new InvalidActionException(targetEmail + " is already banned");
    }

    @Transactional
    public BanView unbanUser(String subject, String targetEmail) throws InvalidActionException, NotFoundException {
        helper.findEntityOrThrow(subject, userRepository, "Subject");
        helper.findEntityOrThrow(targetEmail, userRepository, "Target");
        BanId banId = new BanId(subject, targetEmail);
        Ban ban = helper.findEntityOrThrow(banId, banRepository, "Ban");
        banRepository.delete(ban);
        return new BanView(ban);
    }

    @Transactional
    public UserDTO addBalance(String userEmail, Float balance) throws NotFoundException, InvalidParamsException {
        User user = helper.findEntityOrThrow(userEmail, userRepository, "User");
        if(balance == null)
            throw new InvalidParamsException("Balance cannot be null");
        if(balance <= 0)
            throw new InvalidParamsException("Balance cannot be negative");
        user.addBalance(balance);
        return MapperHelper.mapUserToDTO(user);
    }

    public Collection getOrCreateCollection(User buyer, Album album) {
        return collectionRepository.findById(new CollectionId(album.getId(), buyer.getEmail()))
                .orElseGet(() -> collectionRepository.save(new Collection(album, buyer)));
    }

    public List<AchievementView> getAchievements(String userEmail) throws NotFoundException {
        User user = helper.findEntityOrThrow(userEmail, userRepository, "User");
        return achievementRepository.findByCollection_User(user).stream()
                .map(achievement -> {
                    try {
                        return new AchievementView(achievement.getCompletionDate().truncatedTo(ChronoUnit.SECONDS), getAlbumInformationForUser(userEmail, achievement.getCollection().getAlbum().getId()));
                    } catch (NotFoundException e) {
                        throw new RuntimeException(e);
                    }
                })
                .toList();
    }
}
