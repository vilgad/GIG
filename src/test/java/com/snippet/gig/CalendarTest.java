package com.snippet.gig;

import com.snippet.gig.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CalendarTest extends AbstractIntegrationTest {

    private String createToken(User user) throws Exception {
        MvcResult result = mvc.perform(post("/api/v1/calendar/private/token").header(AUTH, bearer(user)))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).at("/data/token").asText();
    }

    @Test
    void creatingATokenRequiresLogin() throws Exception {
        mvc.perform(post("/api/v1/calendar/private/token")).andExpect(status().isUnauthorized());
    }

    @Test
    void unknownTokenIsNotFound() throws Exception {
        mvc.perform(get("/api/v1/calendar/public/feed/definitely-not-a-real-token.ics"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rotatingTheTokenKillsTheOldLink() throws Exception {
        User user = saveUser("USER");
        String oldToken = createToken(user);
        String newToken = createToken(user);

        assertThat(newToken).isNotEqualTo(oldToken);
        mvc.perform(get("/api/v1/calendar/public/feed/" + oldToken + ".ics")).andExpect(status().isNotFound());
    }

    @Test
    void oldUsernameBasedDownloadIsNoLongerPublic() throws Exception {
        mvc.perform(get("/api/v1/calendar/download/someone")).andExpect(status().isUnauthorized());
    }

    @Test
    void calendarTokenNeverLeaksInUserJson() throws Exception {
        User user = saveUser("USER");
        String token = createToken(user);

        MvcResult result = mvc.perform(get("/api/v1/users/public/get-all-users").header(AUTH, bearer(user)))
                .andExpect(status().isOk())
                .andReturn();
        String body = result.getResponse().getContentAsString();

        assertThat(body).doesNotContain("calendarToken");
        assertThat(body).doesNotContain(token);
    }
}
