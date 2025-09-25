package com.tecnocampus.stickercollectionapp.api;

import com.tecnocampus.stickercollectionapp.application.dto.details.*;
import com.tecnocampus.stickercollectionapp.application.dto.views.*;
import com.tecnocampus.stickercollectionapp.application.exceptions.*;
import com.tecnocampus.stickercollectionapp.application.service.TransactionService;
import com.tecnocampus.stickercollectionapp.application.dto.*;
import com.tecnocampus.stickercollectionapp.application.service.*;
import com.tecnocampus.stickercollectionapp.persistence.ForumRepository;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserRestController {

    private final UserService userService;
    private final StickerService stickerService;
    private final AlbumService albumService;
    private final ForumService forumService;
    private final TransactionService transactionService;
    private final ForumRepository forumRepository;

    public UserRestController(UserService userService, StickerService stickerService,
                              AlbumService albumService, ForumService forumService,
                              TransactionService transactionService, ForumRepository forumRepository) {
        this.userService = userService;
        this.stickerService = stickerService;
        this.albumService = albumService;
        this.forumService = forumService;
        this.transactionService = transactionService;
        this.forumRepository = forumRepository;
    }

    //region USER ENDPOINTS -----------------------------------------------------------------------------------------------------

    // Sprint 4 - Student 3 - Task 1
    @GetMapping("/recommendations")
    @ResponseStatus(HttpStatus.OK)
    public List<UserWithExchangeableStickersView> getRecommendations(@AuthenticationPrincipal Jwt principal) throws NotFoundException {
        String user_email = principal.getSubject();
        return userService.getRecommendations(user_email);
    }

    // Sprint 4 - Student 2 - Task 3
    @GetMapping("/leaderboard")
    @ResponseStatus(HttpStatus.OK)
    public List<UserLeaderboardView> getUsersOrderedByMessages() {
        return userService.getUsersOrderedByMessages();
    }

    @PostMapping("/balance")
    @ResponseStatus(HttpStatus.OK)
    public UserDTO addBalance(@AuthenticationPrincipal Jwt principal, @RequestBody @Valid Map<String, Float> balance) throws NotFoundException, InvalidParamsException {
        String user_email = principal.getSubject();
        return userService.addBalance(user_email, balance.get("balance"));
    }

    // Sprint 1 - Student 1 - Task 2
    @PutMapping("/update")
    @ResponseStatus(HttpStatus.OK)
    public UserDTO updateUser(@AuthenticationPrincipal Jwt principal, @RequestBody @Valid UserDTO userDTO) throws NotFoundException {
        String user_email = principal.getSubject();
        return userService.updateUser(user_email, userDTO);
    }

    //endregion

    //region ALBUM ENDPOINTS ----------------------------------------------------------------------------------------------------

    // Sprint 2 - Student 1 - Task 5
    @GetMapping("/albums/{album_id}/details")
    @ResponseStatus(HttpStatus.OK)
    public AlbumDetails getAlbumDetails(@PathVariable Long album_id) throws NotFoundException {
        return albumService.getAlbumDetails(album_id);
    }

    // Sprint 1 - Student 2 - Task 3
    @GetMapping("/albums/available")
    @ResponseStatus(HttpStatus.OK)
    public List<AlbumView> listPublicAlbumsAvailable() {
        return albumService.findAllPublicAndAvailable();
    }

    // Sprint 2 - Student 1 - Task 6
    @GetMapping("/albums/collecting")
    @ResponseStatus(HttpStatus.OK)
    public List<AlbumView> getCollectingAlbums(@AuthenticationPrincipal Jwt principal) throws NotFoundException {
        String user_email = principal.getSubject();
        return userService.getCollectingAlbums(user_email);
    }

    // Sprint 2 - Student 1 - Task 7
    @GetMapping("/albums/collected")
    @ResponseStatus(HttpStatus.OK)
    public List<CollectionDetails> getCollectedAlbums(@AuthenticationPrincipal Jwt principal) throws Exception {
        String user_email = principal.getSubject();
        return userService.getCollectedAlbums(user_email);
    }

    @GetMapping("/albums/{album_id}/section/{sectionNumber}")
    @ResponseStatus(HttpStatus.OK)
    public SectionDetails getSection(@PathVariable Long album_id, @PathVariable Integer sectionNumber) throws NotFoundException {
        return albumService.getSection(album_id, sectionNumber);
    }

    // Sprint 2 - Student 1 - Task 2.1
    @GetMapping("/albums/sticker")
    @ResponseStatus(HttpStatus.OK)
    public StickerView getSticker(@RequestBody @Valid StickerIdDTO stickerIdDTO) throws Exception {
        return albumService.getSticker(stickerIdDTO);
    }

    // Sprint 3 - Student 3 - Task 3
    @GetMapping("/albums/{albumId}/store")
    public List<TransactionOfferView> listStickersForSale(@AuthenticationPrincipal Jwt principal, @PathVariable Long albumId) {
        String user_email = principal.getSubject();
        return transactionService.listStickersForSale(user_email, albumId);
    }

    // Sprint 2 - Student 1 - Task 3
    @PostMapping("/albums/{album_id}")
    @ResponseStatus(HttpStatus.CREATED)
    public AlbumView collectAlbum(@AuthenticationPrincipal Jwt principal, @PathVariable Long album_id) throws Exception {
        String user_email = principal.getSubject();
        return userService.collectAlbum(user_email, album_id);
    }

    //endregion

    //region STICKER ENDPOINTS --------------------------------------------------------------------------------------------------

    // Sprint 2 - Student 2 - Task 1
    @GetMapping("/stickers")
    @ResponseStatus(HttpStatus.OK)
    public List<CollectionDetails> getStickersFromUser(@AuthenticationPrincipal Jwt principal) throws Exception {
        String user_email = principal.getSubject();
        return stickerService.getStickersFromUser(user_email);
    }

    @PostMapping("/stickers")
    @ResponseStatus(HttpStatus.CREATED)
    public CollectedStickerDetails addStickerToCollection(@AuthenticationPrincipal Jwt principal, @RequestBody @Valid StickerIdDTO stickerData) throws NotFoundException {
        String user_email = principal.getSubject();
        return stickerService.addStickerToCollection(user_email, stickerData);
    }

    //endregion

    //region FORUM ENDPOINTS ----------------------------------------------------------------------------------------------------

    @GetMapping("/forums")
    @ResponseStatus(HttpStatus.OK)
    public List<ForumView> listForums() {
        return forumRepository.findAll().stream().map(ForumView::new).toList();
    }

    // Sprint 2 - Student 3 - Task 1
    @GetMapping("/forums/{forumId}/users")
    @ResponseStatus(HttpStatus.OK)
    public List<UserView> getUsersFromForum(@AuthenticationPrincipal Jwt principal, @PathVariable Long forumId) throws NotFoundException, UserRegistrationdException {
        String user_email = principal.getSubject();
        return userService.getAllUsersFromForum(user_email, forumId);
    }

    // Sprint 1 - Student 3 - Task 4
    @GetMapping("/forums/{forum_id}/messages")
    @ResponseStatus(HttpStatus.OK)
    public List<ForumMessageDetails> getMessagesFromForum(
            @AuthenticationPrincipal Jwt principal,
            @PathVariable Long forum_id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate) throws Exception {
        String user_email = principal.getSubject();
        LocalDateTime fromDateTime = (fromDate != null) ? LocalDateTime.of(fromDate, LocalTime.MIN) : null;
        return forumService.getMessagesFromDate(user_email, forum_id, fromDateTime);
    }

    // Sprint 4 - Student 2 - Task 4
    @GetMapping("/forums/leaderboard")
    @ResponseStatus(HttpStatus.OK)
    public List<ForumLeaderboardView> getForumsOrderedByMessages() {
        return forumService.getForumsOrderedByMessages();
    }

    // Sprint 1 - Student 3 - Task 2
    @PostMapping("/forums/{forumId}")
    @ResponseStatus(HttpStatus.OK)
    public List<ForumView> registerToForum(@AuthenticationPrincipal Jwt principal, @PathVariable Long forumId) throws Exception {
        String user_email = principal.getSubject();
        return userService.registerToForum(forumId, user_email);
    }

    // Sprint 1 - Student 3 - Task 5
    @PostMapping("/forums/{forumId}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public ForumMessageView sendMessageToForum(@AuthenticationPrincipal Jwt principal, @PathVariable Long forumId, @RequestBody @Valid ForumMessageDTO messageDTO) throws Exception {
        String user_email = principal.getSubject();
        return userService.sendMessageToForum(user_email, forumId, messageDTO.content());
    }

    // Sprint 1 - Student 3 - Task 3
    @DeleteMapping("/forums/{forumId}")
    @ResponseStatus(HttpStatus.OK)
    public List<ForumView> unregisterFromForum(@AuthenticationPrincipal Jwt principal, @PathVariable Long forumId) throws Exception {
        String user_email = principal.getSubject();
        return userService.unregisterFromForum(forumId, user_email);
    }

    //endregion

    //region MESSAGE ENDPOINTS --------------------------------------------------------------------------------------------------

    // Sprint 2 - Student 3 - Task 5
    @GetMapping("/messages/{receiver_email}")
    @ResponseStatus(HttpStatus.OK)
    public List<DirectMessageDetails> getConversationWithUser(@AuthenticationPrincipal Jwt principal, @PathVariable String receiver_email) throws NotFoundException {
        String sender_email = principal.getSubject();
        return userService.getConversationWithUser(sender_email, receiver_email);
    }

    // Sprint 2 - Student 3 - Task 2.1
    @PutMapping("/messages/{messageId}/forum")
    @ResponseStatus(HttpStatus.OK)
    public void markForumMessageAsRead(@AuthenticationPrincipal Jwt principal, @PathVariable Long messageId) throws NotFoundException, InvalidActionException {
        String user_email = principal.getSubject();
        userService.markForumMessageAsRead(user_email, messageId);
    }

    // Sprint 2 - Student 3 - Task 2.2
    @PutMapping("/messages/{messageId}/direct")
    @ResponseStatus(HttpStatus.OK)
    public void markDirectMessageAsRead(@AuthenticationPrincipal Jwt principal, @PathVariable Long messageId) throws NotFoundException, InvalidActionException {
        String user_email = principal.getSubject();
        userService.markDirectMessageAsRead(user_email, messageId);
    }

    //endregion

    //region COLLECTION ENDPOINTS -----------------------------------------------------------------------------------------------

    // Sprint 2 - Student 2 - Task 2
    @GetMapping("/collections/{album_id}/details")
    @ResponseStatus(HttpStatus.OK)
    public CollectionDetails getAlbumInformation(@AuthenticationPrincipal Jwt principal, @PathVariable Long album_id) throws Exception {
        String user_email = principal.getSubject();
        return userService.getAlbumInformationForUser(user_email, album_id);
    }

    // Sprint 2 - Student 2 - Task 3
    @GetMapping("/collections/{album_id}/missing")
    @ResponseStatus(HttpStatus.OK)
    public AlbumDetails getMissingStickersByCollection(@AuthenticationPrincipal Jwt principal, @PathVariable Long album_id) throws NotFoundException, CompletedCollectionException {
        String userMail = principal.getSubject();
        return stickerService.getMissingStickersByCollection(userMail, album_id);
    }

    // Sprint 2 - Student 2 - Task 4
    @GetMapping("/collections/{album_id}/collected")
    @ResponseStatus(HttpStatus.OK)
    public CollectionDetails getCollectedStickersByCollection(@AuthenticationPrincipal Jwt principal, @PathVariable Long album_id) throws NotFoundException {
        String userMail = principal.getSubject();
        return stickerService.getCollectedStickersByCollection(userMail, album_id);
    }

    //endregion

    // region BAN ENDPOINTS ----------------------------------------------------------------------------------------------------

    // Sprint 4 - Student 2 - Task 1
    @PostMapping("/ban/{target_email}")
    @ResponseStatus(HttpStatus.OK)
    public BanView banUser(@AuthenticationPrincipal Jwt principal, @PathVariable String target_email) throws InvalidActionException, NotFoundException {
        return userService.banUser(principal.getSubject(), target_email);
    }

    @DeleteMapping("/ban/{target_email}")
    @ResponseStatus(HttpStatus.OK)
    public BanView unbanUser(@AuthenticationPrincipal Jwt principal, @PathVariable String target_email) throws InvalidActionException, NotFoundException {
        return userService.unbanUser(principal.getSubject(), target_email);
    }

    // endregion

    // region ACHIEVEMENT ENDPOINTS --------------------------------------------------------------------------------------------

    @GetMapping("/achievements")
    @ResponseStatus(HttpStatus.OK)
    public List<AchievementView> getAchievements(@AuthenticationPrincipal Jwt principal) throws NotFoundException {
        return userService.getAchievements(principal.getSubject());
    }

    // endregion

}
