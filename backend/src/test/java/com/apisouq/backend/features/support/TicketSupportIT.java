package com.apisouq.backend.features.support;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Sql("/sql/support-test-data.sql")
class TicketSupportIT {

    private static final int SELLER_ID = 9201;
    private static final int BUYER_ID = 9202;
    private static final int BUYER_WITHOUT_TICKETS_ID = 9203;
    private static final int API_ID = 9201;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private UserEntityRepository userEntityRepository;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String bearerTokenFor(int userId) {
        UserEntity user = userEntityRepository.findById(userId).orElseThrow();
        return "Bearer " + jwtService.generateToken(user);
    }

    private static String validBody(int apiId, String subject) {
        return """
                {"apiId": %d, "category": "BUG", "subject": "%s", "message": "Something is broken"}
                """.formatted(apiId, subject);
    }

    @Test
    void shouldReturn401WhenCreatingTicketWithoutToken() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody(API_ID, "No token")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturn401WhenListingTicketsWithoutToken() throws Exception {
        mockMvc.perform(get("/api/tickets/my"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldCreateOpenTicketForAuthenticatedBuyer() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(BUYER_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody(API_ID, "Buyer created ticket")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.apiId").value(API_ID))
                .andExpect(jsonPath("$.apiTitle").value("Support Test API"))
                .andExpect(jsonPath("$.category").value("BUG"))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.adminResponse").doesNotExist())
                .andExpect(jsonPath("$.resolvedAt").doesNotExist())
                .andExpect(jsonPath("$.createdAt").exists());

        Map<String, Object> row = jdbcTemplate.queryForMap(
                "SELECT user_id, api_id, status, admin_id, admin_response, resolved_at, created_at "
                        + "FROM support_tickets WHERE subject = ?", "Buyer created ticket");
        assertThat(row.get("user_id")).isEqualTo(BUYER_ID);
        assertThat(row.get("api_id")).isEqualTo(API_ID);
        assertThat(row.get("status")).isEqualTo("OPEN");
        assertThat(row.get("admin_id")).isNull();
        assertThat(row.get("admin_response")).isNull();
        assertThat(row.get("resolved_at")).isNull();
        assertThat(row.get("created_at")).isNotNull();
    }

    @Test
    void shouldCreateTicketForAuthenticatedSellerToo() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(SELLER_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody(API_ID, "Seller created ticket")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN"));

        Integer ownerId = jdbcTemplate.queryForObject(
                "SELECT user_id FROM support_tickets WHERE subject = ?",
                Integer.class, "Seller created ticket");
        assertThat(ownerId).isEqualTo(SELLER_ID);
    }

    @Test
    void shouldReturn404WhenApiProjectDoesNotExist() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(BUYER_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody(999_999, "Ghost API")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("API project not found"));

        Integer created = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM support_tickets WHERE subject = ?",
                Integer.class, "Ghost API");
        assertThat(created).isZero();
    }

    @Test
    void shouldReturn400WhenBodyIsInvalid() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(BUYER_ID))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"apiId": 9201, "category": "BUG", "subject": " ", "message": "x"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.subject").value("Subject is required"));
    }

    @Test
    void shouldListOnlyCallersTicketsNewestFirstWithApiTitle() throws Exception {
        mockMvc.perform(get("/api/tickets/my")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(SELLER_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].subject").value("Seller newer ticket"))
                .andExpect(jsonPath("$[0].apiTitle").value("Second Support API"))
                .andExpect(jsonPath("$[0].status").value("RESOLVED"))
                .andExpect(jsonPath("$[0].adminResponse").value("We fixed it"))
                .andExpect(jsonPath("$[0].resolvedAt").exists())
                .andExpect(jsonPath("$[1].subject").value("Seller older ticket"))
                .andExpect(jsonPath("$[1].apiTitle").value("Support Test API"))
                .andExpect(jsonPath("$[1].resolvedAt").doesNotExist())
                .andExpect(jsonPath("$[*].subject", not(hasItem("Buyer only ticket"))));

        mockMvc.perform(get("/api/tickets/my")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(BUYER_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].subject").value("Buyer only ticket"))
                .andExpect(jsonPath("$[0].status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$[*].subject", not(hasItem("Seller newer ticket"))));
    }

    @Test
    void shouldReturnEmptyArrayWhenUserHasNoTickets() throws Exception {
        mockMvc.perform(get("/api/tickets/my")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(BUYER_WITHOUT_TICKETS_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
