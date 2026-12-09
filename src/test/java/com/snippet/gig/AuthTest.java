package com.snippet.gig;

import com.snippet.gig.entity.User;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthTest extends AbstractIntegrationTest {

    private Map<String, Object> registrationBody(String username) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", "Test User");
        body.put("dob", "1999-05-20");
        body.put("username", username);
        body.put("email", username + "@example.com");
        body.put("password", PASSWORD);
        return body;
    }

    private void register(Map<String, Object> body, int expectedStatus) throws Exception {
        mvc.perform(post("/api/v1/users/public/create-user").contentType(JSON).content(json(body)))
                .andExpect(status().is(expectedStatus));
    }

    @Test
    void loginReturnsToken() throws Exception {
        User user = saveUser("USER");
        loginRequest(user.getUsername(), PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").isNotEmpty());
    }

    @Test
    void wrongPasswordAndUnknownUserLookIdentical() throws Exception {
        User user = saveUser("USER");
        loginRequest(user.getUsername(), "wrong-password")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid credentials"));
        loginRequest(unique("ghost"), "whatever")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid credentials"));
    }

    @Test
    void accountIsBlockedAfterFiveFailedAttempts() throws Exception {
        User victim = saveUser("USER");
        User other = saveUser("USER");

        for (int i = 0; i < 5; i++) {
            loginRequest(victim.getUsername(), "wrong-password").andExpect(status().isUnauthorized());
        }
        // sahi password ke saath bhi ab block
        loginRequest(victim.getUsername(), PASSWORD).andExpect(status().isTooManyRequests());
        // doosra user prabhavit nahi
        loginRequest(other.getUsername(), PASSWORD).andExpect(status().isOk());
    }

    @Test
    void successfulLoginResetsFailureCounter() throws Exception {
        User user = saveUser("USER");
        for (int i = 0; i < 3; i++) {
            loginRequest(user.getUsername(), "wrong-password").andExpect(status().isUnauthorized());
        }
        loginRequest(user.getUsername(), PASSWORD).andExpect(status().isOk());
        for (int i = 0; i < 3; i++) {
            loginRequest(user.getUsername(), "wrong-password").andExpect(status().isUnauthorized());
        }
        loginRequest(user.getUsername(), PASSWORD).andExpect(status().isOk());
    }

    @Test
    void requestedRolesAreIgnoredAndNewUserIsPlainUser() throws Exception {
        String username = unique("reg");
        Map<String, Object> body = registrationBody(username);
        body.put("roles", List.of("MANAGER"));
        mvc.perform(post("/api/v1/users/public/create-user").contentType(JSON).content(json(body)))
                .andExpect(status().is2xxSuccessful());

        // create-task sirf MANAGER/ADMIN ke liye hai
        mvc.perform(post("/api/v1/tasks/private/create-task")
                        .header(AUTH, "Bearer " + loginToken(username))
                        .contentType(JSON)
                        .content(json(validTaskBody())))
                .andExpect(status().isForbidden());
    }

    @Test
    void registrationWithoutRolesWorks() throws Exception {
        mvc.perform(post("/api/v1/users/public/create-user").contentType(JSON)
                        .content(json(registrationBody(unique("reg")))))
                .andExpect(status().is2xxSuccessful());
    }

    @Test
    void registrationRejectsInvalidInput() throws Exception {
        Map<String, Object> shortUsername = registrationBody(unique("reg"));
        shortUsername.put("username", "ab");
        register(shortUsername, 400);

        Map<String, Object> badChars = registrationBody(unique("reg"));
        badChars.put("username", "john doe!");
        register(badChars, 400);

        Map<String, Object> blankEmail = registrationBody(unique("reg"));
        blankEmail.put("email", "");
        register(blankEmail, 400);

        Map<String, Object> shortPassword = registrationBody(unique("reg"));
        shortPassword.put("password", "short");
        register(shortPassword, 400);
    }

    @Test
    void duplicateRegistrationIsConflict() throws Exception {
        Map<String, Object> body = registrationBody(unique("reg"));
        register(body, 200);
        register(body, 409);
    }
}
