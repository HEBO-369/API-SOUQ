package com.apisouq.backend.features.adminreview;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminReviewSecurityIT {

    private static final String PROJECTS_URL = "/api/v1/admin/projects";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserEntityRepository userEntityRepository;

    private UserEntity admin;
    private UserEntity user;

    @BeforeEach
    void loadSeededUsers() {
        admin = userEntityRepository.findByEmail("admin@apimarket.test").orElseThrow();
        user = userEntityRepository.findByEmail("ahmed.mostafa@example.com").orElseThrow();
    }

    @Test
    void adminCanAccessReviewList() throws Exception {
        mockMvc.perform(get(PROJECTS_URL)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(admin)))
                .andExpect(status().isOk());
    }

    @Test
    void normalUserIsForbiddenFromReviewList() throws Exception {
        mockMvc.perform(get(PROJECTS_URL)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(user)))
                .andExpect(status().isForbidden());
    }

    @Test
    void missingTokenRetainsForbiddenResponse() throws Exception {
        mockMvc.perform(get(PROJECTS_URL))
                .andExpect(status().isForbidden());
    }
}
