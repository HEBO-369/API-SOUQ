package com.apisouq.backend.features.auth.service;
import com.apisouq.backend.features.auth.dto.LoginRequest;
import com.apisouq.backend.features.auth.dto.SignupRequest;
import com.apisouq.backend.features.buyer.repository.BuyerRepository;
import com.apisouq.backend.features.seller.repository.SellerRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
//@ActiveProfiles("test")
@Transactional
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BuyerRepository buyerRepository;

    @Autowired
    private SellerRepository sellerRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void fullAuthFlow_signupLoginAndAccessProtectedRouteWithJwt() throws Exception {
        // 1. Signup a new user
        SignupRequest signup = new SignupRequest();
        signup.setUsername("integration_user");
        signup.setEmail("integration@example.com");
        signup.setPassword("StrongPass123");
        signup.setFirstName("Integration");
        signup.setLastName("Test");

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signup)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.email").value("integration@example.com"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.hasBuyerProfile").value(true))
                .andExpect(jsonPath("$.hasSellerProfile").value(false));

        Integer buyerId = buyerRepository.findAll().stream()
                .filter(buyer -> buyer.getUser().getEmail().equals("integration@example.com"))
                .findFirst()
                .orElseThrow()
                .getUserId();
        assertTrue(buyerRepository.existsById(buyerId));
        assertFalse(sellerRepository.existsById(buyerId));

        // 2. Login with the newly created user
        LoginRequest login = new LoginRequest();
        login.setEmail("integration@example.com");
        login.setPassword("StrongPass123");

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.hasBuyerProfile").value(true))
                .andExpect(jsonPath("$.hasSellerProfile").value(false))
                .andReturn();

        JsonNode json = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String jwtToken = json.get("token").asText();
        assertNotNull(jwtToken);

        // 3. Requesting a protected route WITHOUT token must be blocked (401)
        mockMvc.perform(get("/api/protected-resource"))
                .andExpect(status().isUnauthorized());

        // 4. Requesting a protected route WITH valid Bearer token passes JwtFilter
        // (Returns 404 because /api/protected-resource has no controller, proving security allowed it through)
        int statusWithToken = mockMvc.perform(get("/api/protected-resource")
                        .header("Authorization", "Bearer " + jwtToken))
                .andReturn()
                .getResponse()
                .getStatus();

        assertNotEquals(401, statusWithToken);
        assertNotEquals(403, statusWithToken);
    }

    @Test
    void signup_withSellerRegistration_createsBothProfiles() throws Exception {
        SignupRequest signup = new SignupRequest();
        signup.setUsername("seller_user");
        signup.setEmail("seller@example.com");
        signup.setPassword("StrongPass123");
        signup.setRegisterAsSeller(true);

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signup)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.hasBuyerProfile").value(true))
                .andExpect(jsonPath("$.hasSellerProfile").value(true));

        Integer userId = sellerRepository.findAll().stream()
                .filter(seller -> seller.getUser().getEmail().equals("seller@example.com"))
                .findFirst()
                .orElseThrow()
                .getUserId();

        assertNotNull(userId);
        assertTrue(buyerRepository.existsById(userId));
        assertEquals(0, sellerRepository.findById(userId).orElseThrow()
                .getTotalRevenue().compareTo(java.math.BigDecimal.ZERO));
    }

    @Test
    void signup_withInvalidEmailOrShortPassword_returns400BadRequest() throws Exception {
        SignupRequest invalidSignup = new SignupRequest();
        invalidSignup.setUsername("ab"); // Too short
        invalidSignup.setEmail("not-an-email");
        invalidSignup.setPassword("123"); // Less than 8 chars

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidSignup)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_withWrongPassword_isRejected() throws Exception {
        SignupRequest signup = new SignupRequest();
        signup.setUsername("wrongpass_user");
        signup.setEmail("wrongpass@example.com");
        signup.setPassword("CorrectPass123");

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signup)))
                .andExpect(status().isCreated());

        LoginRequest badLogin = new LoginRequest();
        badLogin.setEmail("wrongpass@example.com");
        badLogin.setPassword("WrongPass999");

        int status = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badLogin)))
                .andReturn()
                .getResponse()
                .getStatus();

        // 401 if GlobalExceptionHandler is present, 403 by default Spring Security
        assertTrue(status == 401 || status == 403);
    }
}