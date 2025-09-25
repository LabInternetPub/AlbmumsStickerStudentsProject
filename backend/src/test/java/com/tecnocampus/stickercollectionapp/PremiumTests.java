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
class PremiumTests {

    @Autowired
    private MockMvc mockMvc;

    private static String PREMIUM_TOKEN;

    @BeforeAll
    static void setup() {
        PREMIUM_TOKEN = "";
    }

    @Test
    @Order(1)
    void loginPremium() throws Exception {
        PREMIUM_TOKEN = login("mteresa@example.com", "password123");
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
    void sendMessageToUser() throws Exception {
        mockMvc.perform(post("/api/premium/messages")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + PREMIUM_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"receiver\" : \"akoome@example.com\",\"content\":\"ADAM!!! Long time no see!\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    @Order(3)
    void getUsersWithSpareStickers() throws Exception {
        mockMvc.perform(get("/api/premium/stickers/spare")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + PREMIUM_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"album\" : 1,\"section\":1,\"sticker\":1}"))
                .andExpect(status().isOk());
    }

    @Test
    @Order(4)
    void giftSticker() throws Exception {
        mockMvc.perform(post("/api/premium/stickers/gift")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + PREMIUM_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"receiver\" : \"akoome@example.com\",\"album\" : 2,\"section\":1,\"sticker\":1}"))
                .andExpect(status().isCreated());
    }

    @Test
    @Order(5)
    void createTrade() throws Exception {
        mockMvc.perform(post("/api/premium/trades")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + PREMIUM_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"receiver\" : \"akoome@example.com\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    @Order(6)
    void addStickerToTrade() throws Exception {
        mockMvc.perform(put("/api/premium/trades/1/offer")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + PREMIUM_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"album\" : 2,\"section\":1,\"sticker\":2}"))
                .andExpect(status().isOk());
    }

    @Test
    @Order(7)
    void requestStickerFromTrade() throws Exception {
        mockMvc.perform(put("/api/premium/trades/1/request")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + PREMIUM_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"album\" : 1,\"section\":2,\"sticker\":2}"))
                .andExpect(status().isOk());
    }

    @Test
    @Order(8)
    void acceptTrade() throws Exception {
        mockMvc.perform(put("/api/premium/trades/1/accept")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + PREMIUM_TOKEN))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/premium/trades/1/accept")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + login("akoome@example.com", "password123")))
                .andExpect(status().isOk());
    }

    @Test
    @Order(9)
    void putStickerOnSale() throws Exception {
        mockMvc.perform(post("/api/premium/transactions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + PREMIUM_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"album\" : 2,\"section\":1,\"sticker\":3,\"price\":10}"))
                .andExpect(status().isCreated());
    }

    @Test
    @Order(10)
    void buySticker() throws Exception {
        mockMvc.perform(put("/api/premium/transactions/1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + login("akoome@example.com", "password123")))
                .andExpect(status().isAccepted());
    }

}
