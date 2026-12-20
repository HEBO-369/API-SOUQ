package com.apisouq.backend.features.seller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Sql("/sql/checkout-test-data.sql")
@WithMockUser(username = "seller.ok@test.local")
class SubscriptionPlanControllerIT {
    private static final String BASE = "/api/projects/9101/plans";
    private static final String BODY = """
            {"name":" Team ","price":12.50,"durationDays":10,"requestLimit":null,
            "rateLimitPerMinute":60,"isActive":true}
            """;
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;

    @Test
    void managesPlansIncludingInactiveAndUnlimited() throws Exception {
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Team"))
                .andExpect(jsonPath("$.apiId").value(9101)).andExpect(jsonPath("$.requestLimit").isEmpty());
        mvc.perform(get(BASE)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(3));
        mvc.perform(put(BASE + "/9102").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk()).andExpect(jsonPath("$.price").value(12.50))
                .andExpect(jsonPath("$.durationDays").value(10)).andExpect(jsonPath("$.isActive").value(true));
        for (boolean active : new boolean[]{false, true}) {
            mvc.perform(patch(BASE + "/9102/status").contentType(MediaType.APPLICATION_JSON)
                    .content("{\"isActive\":" + active + "}"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.isActive").value(active));
        }
    }

    @Test
    @WithMockUser(username = "seller.off@test.local")
    void cannotManageSomeoneElsesProject() throws Exception {
        mvc.perform(get(BASE)).andExpect(status().isForbidden());
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(BODY)).andExpect(status().isForbidden());
        mvc.perform(put(BASE + "/9101").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isForbidden());
        mvc.perform(patch(BASE + "/9101/status").contentType(MediaType.APPLICATION_JSON).content("{\"isActive\":false}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void cannotMoveOrToggleAnUnrelatedPlan() throws Exception {
        mvc.perform(put(BASE + "/9103").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isNotFound());
        mvc.perform(patch(BASE + "/9103/status").contentType(MediaType.APPLICATION_JSON).content("{\"isActive\":false}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void cannotBypassLastPlanOrReviewGuards() throws Exception {
        mvc.perform(put(BASE + "/9101").contentType(MediaType.APPLICATION_JSON).content(BODY.replace("true", "false")))
                .andExpect(status().isConflict());
        mvc.perform(patch(BASE + "/9101/status").contentType(MediaType.APPLICATION_JSON).content("{\"isActive\":false}"))
                .andExpect(status().isConflict());
    }

    @Test
    void reviewFreezesWritesButKeepsPlansReadable() throws Exception {
        jdbc.update("UPDATE api_projects SET state='PENDING_REVIEW' WHERE id=9101");
        mvc.perform(get(BASE)).andExpect(status().isOk()).andExpect(jsonPath("$[0].isActive").value(false));
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(BODY)).andExpect(status().isConflict());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Team| ", "12.50|0", "12.50|4.99", "12.50|5.123", "10|0", "10|2.5",
            "null|-1", "60|0", "true|null"})
    void rejectsInvalidFields(String replacement) throws Exception {
        String[] parts = replacement.split("[|]");
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(BODY.replace(parts[0], parts[1])))
                .andExpect(status().isBadRequest());
    }
}
