package com.apisouq.backend.features.seller;

import com.apisouq.backend.features.seller.validation.DnsResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.net.InetAddress;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Sql("/sql/checkout-test-data.sql")
@WithMockUser(username = "seller.ok@test.local")
class ProjectPublishingIT {
    private static final String PUBLISH = "/api/projects/9101/publish";
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @MockitoBean DnsResolver dns;

    @BeforeEach
    void draft() throws Exception {
        jdbc.update("UPDATE api_projects SET state='DRAFT', status='DRAFT', hosting_type='EXTERNAL', " +
                "external_base_url='https://provider.test/v1' WHERE id=9101");
        when(dns.resolve("provider.test")).thenReturn(new InetAddress[]{InetAddress.getByName("8.8.8.8")});
    }

    private void endpoint(int id, boolean active, String schema) {
        jdbc.update("""
                INSERT INTO api_endpoints (id, api_id, name, path, http_method, is_active, io_schema)
                VALUES (?, 9101, 'Weather', '/weather', 'GET', ?, CAST(? AS jsonb))
                """, id, active, schema);
    }

    @ParameterizedTest
    @ValueSource(strings = {"DRAFT", "PENDING_REVIEW", "REJECTED", "ARCHIVED"})
    void legacyStatusCannotExposeUnpublishedProjects(String state) throws Exception {
        jdbc.update("UPDATE api_projects SET state=?, status='ACTIVE' WHERE id=9101", state);
        mvc.perform(get("/api/v1/projects/9101")).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/projects/slug/checkout-ocr-api")).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/subscriptions/checkout/plans/9101")).andExpect(status().isNotFound());
    }

    @Test
    void legacySecretCannotBlockSellerDashboardOrLeakThroughProjectList() throws Exception {
        mvc.perform(get("/api/projects/getAllProjectsOfProvider"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(9101))
                .andExpect(jsonPath("$[0].gatewaySecret").isEmpty());
    }

//    @Test
//    void changingPublishedProviderCannotBypassBaseUrlValidation() throws Exception {
//        jdbc.update("UPDATE api_projects SET state='PUBLISHED' WHERE id=9101");
//        mvc.perform(put("/api/projects").contentType("application/json")
//                        .content("""
//                                {"id":9101,"externalBaseUrl":"http://localhost"}
//                                """))
//                .andExpect(status().isBadRequest())
//                .andExpect(jsonPath("$[0].field").value("externalBaseUrl"));
//    }

    @Test
    void submitsOnlyOnceAndFreezesEditsUntilReview() throws Exception {
        endpoint(9201, true, """
                {"responses":[{"status":404},{"status":200}]}
                """);
        endpoint(9202, false, "{}");
        mvc.perform(post(PUBLISH)).andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("PENDING_REVIEW"))
                .andExpect(jsonPath("$.status").value("PENDING_REVIEW"));
        assertThat(jdbc.queryForObject("SELECT state FROM api_projects WHERE id=9101", String.class))
                .isEqualTo("PENDING_REVIEW");
        mvc.perform(post(PUBLISH)).andExpect(status().isConflict());
        mvc.perform(delete("/api/endpoints/deleteEndpoint/9201")).andExpect(status().isConflict());
        mvc.perform(put("/api/projects").contentType("application/json").content("{\"id\":9101}"))
                .andExpect(status().isConflict());
    }

//    @Test
//    void returnsAllMissingRequirementsAndLeavesDraftUnchanged() throws Exception {
//        endpoint(9201, false, "{}");
//        jdbc.update("UPDATE api_projects SET external_base_url=null WHERE id=9101");
//        jdbc.update("UPDATE subscription_plans SET is_active=false WHERE api_id=9101");
//        mvc.perform(post(PUBLISH)).andExpect(status().isBadRequest())
//                .andExpect(jsonPath("$[*].code", containsInAnyOrder("BASE_URL_REQUIRED", "NO_ACTIVE_ENDPOINT", "NO_ACTIVE_PLAN")));
//        assertThat(jdbc.queryForObject("SELECT state FROM api_projects WHERE id=9101", String.class)).isEqualTo("DRAFT");
//    }

    @Test
    void reportsEachInvalidActiveEndpoint() throws Exception {
        endpoint(9201, true, "{}");
        endpoint(9202, true, """
                {"responses":[{"status":201},{"status":"200"}]}
                """);
        endpoint(9203, true, """
                {"responses":[{"status":200}]}
                """);
        mvc.perform(post(PUBLISH)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[*].field", containsInAnyOrder("endpoints[9201].responses", "endpoints[9202].responses")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"PUBLISHED","PENDING_REVIEW","REJECTED","ARCHIVED"})
    void onlyDraftCanBeSubmitted(String state) throws Exception {
        jdbc.update("UPDATE api_projects SET state=? WHERE id=9101", state);
        mvc.perform(post(PUBLISH)).andExpect(status().isConflict());
        verifyNoInteractions(dns);
    }

    @Test
    @WithMockUser(username = "seller.off@test.local")
    void cannotSubmitAnotherProjectOrClaimItsEndpoints() throws Exception {
        endpoint(9201, true, "{}");
        mvc.perform(post(PUBLISH)).andExpect(status().isForbidden());
        mvc.perform(get("/api/endpoints/getCertainEndPoint/9102/9201")).andExpect(status().isNotFound());
        mvc.perform(put("/api/endpoints/updateEndpoint").contentType("application/json")
                .content("{\"apiProjectID\":9102,\"id\":9201}")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/endpoints/deleteEndpoint/9201")).andExpect(status().isForbidden());
        verifyNoInteractions(dns);
    }
}
