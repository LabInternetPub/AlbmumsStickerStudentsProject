package com.tecnocampus.stickercollectionapp.api;

import com.tecnocampus.stickercollectionapp.application.dto.*;
import com.tecnocampus.stickercollectionapp.application.dto.details.AlbumDetails;
import com.tecnocampus.stickercollectionapp.application.dto.details.TradeDetails;
import com.tecnocampus.stickercollectionapp.application.dto.views.AlbumView;
import com.tecnocampus.stickercollectionapp.application.exceptions.InvalidParamsException;
import com.tecnocampus.stickercollectionapp.application.exceptions.NotFoundException;
import com.tecnocampus.stickercollectionapp.application.service.AlbumService;
import com.tecnocampus.stickercollectionapp.application.service.StickerService;
import com.tecnocampus.stickercollectionapp.application.service.TradeService;
import com.tecnocampus.stickercollectionapp.application.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminRestController {

    UserService userService;
    AlbumService albumService;
    StickerService stickerService;
    TradeService tradeService;

    public AdminRestController(UserService userService, AlbumService albumService,
                               StickerService stickerService, TradeService tradeService) {
        this.userService = userService;
        this.albumService = albumService;
        this.stickerService = stickerService;
        this.tradeService = tradeService;
    }

    //region USER ENDPOINTS -----------------------------------------------------------------------------------------------------

    // Sprint 1 - Student 1 - Task 3
    @GetMapping("/users")
    @ResponseStatus(HttpStatus.OK)
    public List<UserDTO> getAllUsers() {
        return userService.getAllUsers();
    }

    // Sprint 1 - Student 1 - Task 4
    @GetMapping("/users/registered")
    @ResponseStatus(HttpStatus.OK)
    public List<UserDTO> getUsersRegisteredDuringTheLastPeriod(@RequestBody @Valid TimePeriodDTO timePeriodDTO) throws InvalidParamsException {
        return userService.getUsersRegisteredDuringTheLastPeriod(timePeriodDTO);
    }

    @DeleteMapping("/users/{target_email}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public UserDTO deleteUser(@PathVariable String target_email) throws NotFoundException {
        return userService.deleteUser(target_email);
    }

    //endregion--

    //region ALBUM ENDPOINTS ----------------------------------------------------------------------------------------------------

    // Sprint 1 - Student 2 - Task 2
    @GetMapping("/albums")
    @ResponseStatus(HttpStatus.OK)
    public List<AlbumView> listAlbumsWithSectionsAndStickerCount() {
        return albumService.getAlbumsWithSections();
    }

    // Sprint 2 - Student 1 - Task 4
    @GetMapping("/albums/{album_id}/followers")
    @ResponseStatus(HttpStatus.OK)
    public List<UserDTO> getUsersFollowingAlbum(@PathVariable Long album_id) throws NotFoundException {
        return userService.getUsersFollowingAlbum(album_id);
    }

    // Sprint 1 - Student 2 - Task 1.1
    // Sprint 1 - Student 3 - Task 1
    @PostMapping("/albums")
    @ResponseStatus(HttpStatus.CREATED)
    public AlbumView createAlbum(@AuthenticationPrincipal Jwt principal, @RequestBody @Valid AlbumDTO albumData) throws NotFoundException, InvalidParamsException {
        String editor_email = principal.getSubject();
        return albumService.createAlbum(albumData, editor_email);
    }

    // Sprint 1 - Student 2 - Task 1.2
    @PostMapping ("/albums/{album_id}/sections")
    @ResponseStatus(HttpStatus.CREATED)
    public AlbumView addSectionToAlbum(@PathVariable Long album_id, @RequestBody @Valid SectionDTO sectionData) throws NotFoundException {
        return albumService.addSectionToAlbum(album_id, sectionData);
    }

    // Sprint 1 - Student 2 - Task 1.3
    @PostMapping("/albums/{album_id}/sections/{sectionNumber}/stickers")
    @ResponseStatus(HttpStatus.CREATED)
    public StickerDTO createSticker(@RequestBody @Valid StickerDTO stickerData, @PathVariable Long album_id, @PathVariable int sectionNumber) throws NotFoundException, InvalidParamsException {
        return stickerService.createSticker(stickerData, album_id, sectionNumber);
    }

    // Sprint 2 - Student 1 - Task 1
    @PutMapping("/albums/{album_id}/toggle")
    @ResponseStatus(HttpStatus.OK)
    public AlbumView toggleAlbumVisibility(@AuthenticationPrincipal Jwt principal, @PathVariable Long album_id) throws Exception {
        String user_email = principal.getSubject();
        return userService.toggleAlbumVisibility(user_email, album_id);
    }

    //endregion

    //region STICKER ENDPOINTS --------------------------------------------------------------------------------------------------

    @GetMapping("/stickers")
    public List<AlbumDetails> listStickers() {
        return albumService.getAlbumsWithSectionsAndStickers();
    }

    //endregion

    //region TRADE ENDPOINTS ----------------------------------------------------------------------------------------------------

    @GetMapping("/trades")
    public List<TradeDetails> listTrades() {
        return tradeService.listAllTrades();
    }

    //endregion

}
