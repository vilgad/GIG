package com.snippet.gig;

import com.snippet.gig.entity.User;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SecurityAccessTest extends AbstractIntegrationTest {

    @Test
    void pingIsPublic() throws Exception {
        mvc.perform(get("/api/v1/ping/check")).andExpect(status().isOk());
    }

    @Test
    void anonymousCannotReadUsers() throws Exception {
        mvc.perform(get("/api/v1/users/public/get-all-users")).andExpect(status().isUnauthorized());
    }

    @Test
    void loggedInUserCanReadUsers() throws Exception {
        User user = saveUser("USER");
        mvc.perform(get("/api/v1/users/public/get-all-users").header(AUTH, bearer(user)))
                .andExpect(status().isOk());
    }

    @Test
    void garbageTokenIsRejectedOnProtectedEndpoint() throws Exception {
        mvc.perform(get("/api/v1/users/public/get-all-users").header(AUTH, "Bearer not.a.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void garbageTokenDoesNotBlockLogin() throws Exception {
        User user = saveUser("USER");
        mvc.perform(post("/api/v1/auth/login")
                        .header(AUTH, "Bearer not.a.token")
                        .contentType(JSON)
                        .content(json(Map.of("username", user.getUsername(), "password", PASSWORD))))
                .andExpect(status().isOk());
    }

    @Test
    void sendEmailEndpointIsGone() throws Exception {
        User user = saveUser("USER");
        mvc.perform(post("/api/v1/email/public/send-email")
                        .header(AUTH, bearer(user)).contentType(JSON).content("{}"))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/email/public/send-email").contentType(JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unknownUrlIsNotFoundNotServerError() throws Exception {
        User user = saveUser("USER");
        mvc.perform(get("/api/v1/does-not-exist").header(AUTH, bearer(user)))
                .andExpect(status().isNotFound());
    }

    @Test
    void wrongHttpMethodIsMethodNotAllowed() throws Exception {
        mvc.perform(get("/api/v1/auth/login")).andExpect(status().isMethodNotAllowed());
    }

    @Test
    void malformedJsonIsBadRequest() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(JSON).content("{bad"))
                .andExpect(status().isBadRequest());
    }
}
