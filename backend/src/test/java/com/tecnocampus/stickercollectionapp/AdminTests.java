package com.tecnocampus.stickercollectionapp;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AdminTests {

    @Autowired
    private MockMvc mockMvc;

    private static String ADMIN_TOKEN;
    private static String PREMIUM_TOKEN;
    private static String FREE_TOKEN;
    private static final String CREATED_ALBUM_ID = "3"; // Replace with dynamic ID if needed

    @BeforeAll
    static void setup() {
        ADMIN_TOKEN = "";
        PREMIUM_TOKEN = "";
        FREE_TOKEN = "";
    }

    @Test
    @Order(1)
    void loginAdmin() throws Exception {
        ADMIN_TOKEN = login("akoome@example.com", "password123");
    }

    @Test
    @Order(1)
    void loginPremium() throws Exception {
        PREMIUM_TOKEN = login("mteresa@example.com", "password123");
    }

    @Test
    @Order(1)
    void loginFree() throws Exception {
        FREE_TOKEN = login("johndoe@example.com", "password123");
    }

    private String login(String email, String password) throws Exception {
        String credentials = java.util.Base64.getEncoder().encodeToString((email + ":" + password).getBytes());
        return mockMvc.perform(post("/api/auth/login")
                        .header(HttpHeaders.AUTHORIZATION, "Basic " + credentials)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    @Test
    @Order(2)
    void testGetAllUsers() throws Exception {
        mockMvc.perform(get("/api/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + ADMIN_TOKEN))
                .andExpect(status().isOk());
    }

    @Test
    void testGetAllUsersNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testGetAllUsersAsPremium() throws Exception {
        mockMvc.perform(get("/api/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + PREMIUM_TOKEN))
                .andExpect(status().isForbidden());
    }

    @Test
    void testGetAllUsersAsFree() throws Exception {
        mockMvc.perform(get("/api/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(3)
    void testGetUsersByRegistrationPeriod() throws Exception {
        String requestBody = """
                {
                    "time_period": "DAYS",
                    "quantity": 1
                }
                """;

        mockMvc.perform(get("/api/admin/users/registered")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + ADMIN_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk());
    }

    @Test
    void testGetUsersByRegistrationPeriodWrongPeriod() throws Exception {
        String requestBody = """
                {
                    "timeperiod": "YEARS",
                    "quantity": 1
                }
                """;

        mockMvc.perform(get("/api/admin/users/registered")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + ADMIN_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotAcceptable());
    }

    @Test
    @Order(4)
    void testCreateAlbum() throws Exception {
        String albumJson = """
                {
                    "name": "Admin Album",
                    "end_date": "2025-12-31"
                }
                """;

        mockMvc.perform(post("/api/admin/albums")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + ADMIN_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(albumJson))
                .andExpect(status().isCreated());
    }

    @Test
    void testCreateAlbumNotAuthenticated() throws Exception {
        String albumJson = """
                {
                    "name": "Admin Album",
                    "end_date": "2025-12-31"
                }
                """;

        mockMvc.perform(post("/api/admin/albums")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(albumJson))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testCreateAlbumAsPremium() throws Exception {
        String albumJson = """
                {
                    "name": "Admin Album",
                    "end_date": "2025-12-31"
                }
                """;

        mockMvc.perform(post("/api/admin/albums")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + PREMIUM_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(albumJson))
                .andExpect(status().isForbidden());
    }

    @Test
    void testCreateAlbumAsFree() throws Exception {
        String albumJson = """
                {
                    "name": "Admin Album",
                    "end_date": "2025-12-31"
                }
                """;

        mockMvc.perform(post("/api/admin/albums")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(albumJson))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(5)
    void testAddSectionToAlbum() throws Exception {
        String sectionJson = """
                {
                    "name": "Section 1",
                    "description": "First section of the album"
                }
                """;

        mockMvc.perform(post("/api/admin/albums/%s/sections".formatted(CREATED_ALBUM_ID))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + ADMIN_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(sectionJson))
                .andExpect(status().isCreated());

    }

    @Test
    void testAddSectionToAlbumNotAuthenticated() throws Exception {
        String sectionJson = """
                {
                    "name": "Section 1",
                    "description": "First section of the album"
                }
                """;

        mockMvc.perform(post("/api/admin/albums/%s/sections".formatted(CREATED_ALBUM_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(sectionJson))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testAddSectionToAlbumAsPremium() throws Exception {
        String sectionJson = """
                {
                    "name": "Section 1",
                    "description": "First section of the album"
                }
                """;

        mockMvc.perform(post("/api/admin/albums/%s/sections".formatted(CREATED_ALBUM_ID))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + PREMIUM_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(sectionJson))
                .andExpect(status().isForbidden());
    }

    @Test
    void testAddSectionToAlbumAsFree() throws Exception {
        String sectionJson = """
                {
                    "name": "Section 1",
                    "description": "First section of the album"
                }
                """;

        mockMvc.perform(post("/api/admin/albums/%s/sections".formatted(CREATED_ALBUM_ID))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(sectionJson))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(6)
    void testAddStickerToSection() throws Exception {
        String stickerJson = """
                {
                    "title": "Legendary Sticker",
                    "description": "A rare and valuable sticker",
                    "image": "legendary_sticker.png",
                    "type": "LEGENDARY"
                }
                """;

        mockMvc.perform(post("/api/admin/albums/%s/sections/1/stickers".formatted(CREATED_ALBUM_ID))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + ADMIN_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(stickerJson))
                .andExpect(status().isCreated());
    }

    @Test
    void testAddStickerToSectionNotAuthenticated() throws Exception {
        String stickerJson = """
                {
                    "title": "Legendary Sticker",
                    "description": "A rare and valuable sticker",
                    "image": "legendary_sticker.png",
                    "type": "LEGENDARY"
                }
                """;

        mockMvc.perform(post("/api/admin/albums/%s/sections/1/stickers".formatted(CREATED_ALBUM_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(stickerJson))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testAddStickerToSectionAsPremium() throws Exception {
        String stickerJson = """
                {
                    "title": "Legendary Sticker",
                    "description": "A rare and valuable sticker",
                    "image": "legendary_sticker.png",
                    "type": "LEGENDARY"
                }
                """;

        mockMvc.perform(post("/api/admin/albums/%s/sections/1/stickers".formatted(CREATED_ALBUM_ID))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + PREMIUM_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(stickerJson))
                .andExpect(status().isForbidden());
    }

    @Test
    void testAddStickerToSectionAsFree() throws Exception {
        String stickerJson = """
                {
                    "title": "Legendary Sticker",
                    "description": "A rare and valuable sticker",
                    "image": "legendary_sticker.png",
                    "type": "LEGENDARY"
                }
                """;

        mockMvc.perform(post("/api/admin/albums/%s/sections/1/stickers".formatted(CREATED_ALBUM_ID))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(stickerJson))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(7)
    void testToggleAlbumVisibility() throws Exception {
        mockMvc.perform(put("/api/admin/albums/%s/toggle".formatted(CREATED_ALBUM_ID))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + ADMIN_TOKEN))
                .andExpect(status().isOk());
    }

    @Test
    void testToggleAlbumVisibilityNotAuthenticated() throws Exception {
        mockMvc.perform(put("/api/admin/albums/%s/toggle".formatted(CREATED_ALBUM_ID)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testToggleAlbumVisibilityAsPremium() throws Exception {
        mockMvc.perform(put("/api/admin/albums/%s/toggle".formatted(CREATED_ALBUM_ID))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + PREMIUM_TOKEN))
                .andExpect(status().isForbidden());
    }

    @Test
    void testToggleAlbumVisibilityAsFree() throws Exception {
        mockMvc.perform(put("/api/admin/albums/%s/toggle".formatted(CREATED_ALBUM_ID))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(8)
    void testGetAllStickers() throws Exception {
        mockMvc.perform(get("/api/admin/stickers")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + ADMIN_TOKEN))
                .andExpect(status().isOk());
    }

    @Test
    void testGetAllStickersNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/admin/stickers"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testGetAllStickersAsPremium() throws Exception {
        mockMvc.perform(get("/api/admin/stickers")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + PREMIUM_TOKEN))
                .andExpect(status().isForbidden());
    }

    @Test
    void testGetAllStickersAsFree() throws Exception {
        mockMvc.perform(get("/api/admin/stickers")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(9)
    void testGetUsersFollowingAlbum() throws Exception {
        mockMvc.perform(get("/api/admin/albums/%s/followers".formatted(CREATED_ALBUM_ID))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + ADMIN_TOKEN))
                .andExpect(status().isOk());
    }

    @Test
    void testGetUsersFollowingAlbumNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/admin/albums/%s/followers".formatted(CREATED_ALBUM_ID)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testGetUsersFollowingAlbumAsPremium() throws Exception {
        mockMvc.perform(get("/api/admin/albums/%s/followers".formatted(CREATED_ALBUM_ID))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + PREMIUM_TOKEN))
                .andExpect(status().isForbidden());
    }

    @Test
    void testGetUsersFollowingAlbumAsFree() throws Exception {
        mockMvc.perform(get("/api/admin/albums/%s/followers".formatted(CREATED_ALBUM_ID))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(10)
    void testGetAllTrades() throws Exception {
        mockMvc.perform(get("/api/admin/trades")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + ADMIN_TOKEN))
                .andExpect(status().isOk());
    }

    @Test
    void testGetAllTradesNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/admin/trades"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testGetAllTradesAsPremium() throws Exception {
        mockMvc.perform(get("/api/admin/trades")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + PREMIUM_TOKEN))
                .andExpect(status().isForbidden());
    }

    @Test
    void testGetAllTradesAsFree() throws Exception {
        mockMvc.perform(get("/api/admin/trades")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN))
                .andExpect(status().isForbidden());
    }
}
