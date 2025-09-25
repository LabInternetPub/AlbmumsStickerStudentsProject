package com.tecnocampus.stickercollectionapp;

import jakarta.transaction.Transactional;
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
class FreeTests {

    @Autowired
    private MockMvc mockMvc;

    private static String FREE_TOKEN;

    @BeforeAll
    static void setup() {
        FREE_TOKEN = "";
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
    void getRecommendations() throws Exception {
        mockMvc.perform(get("/api/users/recommendations")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @Order(3)
    void getUserLeaderboard() throws Exception {
        mockMvc.perform(get("/api/users/leaderboard")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @Order(4)
    void addBalance() throws Exception {
        mockMvc.perform(post("/api/users/balance")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"balance\":100}"))
                .andExpect(status().isOk());
    }

    @Test
    @Order(5)
    void updateProfile() throws Exception {
        mockMvc.perform(put("/api/users/update")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"John Doe\"}"))
                .andExpect(status().isOk());
    }

    @Test
    @Order(6)
    void getAlbumDetails() throws Exception {
        mockMvc.perform(get("/api/users/albums/1/details")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @Order(7)
    void getAvailableAlbums() throws Exception {
        mockMvc.perform(get("/api/users/albums/available")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @Order(8)
    void getCollectingAlbums() throws Exception {
        mockMvc.perform(get("/api/users/albums/collecting")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @Order(9)
    void getCollectedAlbums() throws Exception {
        mockMvc.perform(get("/api/users/albums/collected")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @Order(10)
    void getSectionFromAlbum() throws Exception {
        mockMvc.perform(get("/api/users/albums/1/section/1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @Order(11)
    void getStickerInformationByNumberRelativeToSection() throws Exception {
        mockMvc.perform(get("/api/users/albums/sticker")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"album\":\"1\",\"section\":\"2\",\"sticker\":\"2\"}"))
                .andExpect(status().isOk());
    }

    @Test
    @Order(11)
    void getStickerInformationByNumberRelativeToAlbum() throws Exception {
        mockMvc.perform(get("/api/users/albums/sticker")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"album\":\"1\",\"sticker\":\"5\"}"))
                .andExpect(status().isOk());
    }

    @Test
    @Order(12)
    void testBothStickerInformationEndpoints() throws Exception {
        String first = mockMvc.perform(get("/api/users/albums/sticker")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"album\":\"1\",\"section\":\"2\",\"sticker\":\"1\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String second = mockMvc.perform(get("/api/users/albums/sticker")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"album\":\"1\",\"sticker\":\"6\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        Assertions.assertEquals(first, second);
    }

    @Test
    @Order(13)
    void getAllStickersOnSaleFromAlbum() throws Exception {
        mockMvc.perform(get("/api/users/albums/6/store")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @Order(14)
    void collectAlbum() throws Exception {
        mockMvc.perform(post("/api/users/albums/1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotAcceptable());
        //because user already has the album
    }

    @Test
    @Order(15)
    void getAllMyStickers() throws Exception {
        mockMvc.perform(get("/api/users/stickers")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @Order(16)
    void addStickerToMyCollection() throws Exception {
        mockMvc.perform(post("/api/users/stickers")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"album\":\"1\",\"section\":\"1\",\"sticker\":\"2\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    @Order(17)
    void getAllForums() throws Exception {
        mockMvc.perform(get("/api/users/forums")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @Order(18)
    void getUsersFromForum() throws Exception {
        mockMvc.perform(get("/api/users/forums/1/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @Order(19)
    void getMessagesFromForum() throws Exception {
        mockMvc.perform(get("/api/users/forums/1/messages")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @Order(20)
    void getForumLeaderboard() throws Exception {
        mockMvc.perform(get("/api/users/forums/leaderboard")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @Order(21)
    void registerToForum() throws Exception {
        mockMvc.perform(post("/api/users/forums/1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
        //because user is already registered
    }

    @Test
    @Order(22)
    void sendMessageToForum() throws Exception {
        mockMvc.perform(post("/api/users/forums/1/messages")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Hello!\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    @Order(23)
    void unregisterFromForum() throws Exception {
        mockMvc.perform(delete("/api/users/forums/1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @Order(24)
    void getConversationWithUser() throws Exception {
        mockMvc.perform(get("/api/users/messages/akoome@example.com")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @Order(25)
    void markDirectMessageAsRead() throws Exception {
        mockMvc.perform(put("/api/users/messages/2/direct")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @Order(26)
    void markForumMessageAsRead() throws Exception {
        mockMvc.perform(put("/api/users/messages/5/forum")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @Order(27)
    void getCollectionDetails() throws Exception {
        mockMvc.perform(get("/api/users/collections/1/details")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @Order(28)
    void getMissingStickersByCollection() throws Exception {
        mockMvc.perform(get("/api/users/collections/2/missing")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @Order(29)
    void getCollectedStickersByCollection() throws Exception {
        mockMvc.perform(get("/api/users/collections/1/collected")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @Order(30)
    void banUser () throws Exception {
        mockMvc.perform(post("/api/users/ban/akoome@example.com")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @Order(31)
    void unbanUser () throws Exception {
        mockMvc.perform(delete("/api/users/ban/akoome@example.com")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @Order(32)
    void getUserAchievements() throws Exception {
        mockMvc.perform(get("/api/users/achievements")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + FREE_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
