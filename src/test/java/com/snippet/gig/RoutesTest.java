package com.snippet.gig;

import com.snippet.gig.entity.Project;
import com.snippet.gig.entity.User;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * RESTful route layout: literal paths (by-email, by-username, kanban) must win over {id} paths,
 * and the old verb-style /public/ and /private/ routes must be gone.
 */
class RoutesTest extends AbstractIntegrationTest {

    @Test
    void userByIdResolves() throws Exception {
        User user = saveUser("USER");
        mvc.perform(get("/api/v1/users/{id}", user.getId()).header(AUTH, bearer(user)))
                .andExpect(status().isOk());
    }

    @Test
    void userByEmailIsNotParsedAsAnId() throws Exception {
        User user = saveUser("USER");
        mvc.perform(get("/api/v1/users/by-email").param("email", user.getEmail()).header(AUTH, bearer(user)))
                .andExpect(status().isOk());
    }

    @Test
    void userByUsernameIsNotParsedAsAnId() throws Exception {
        User user = saveUser("USER");
        mvc.perform(get("/api/v1/users/by-username").param("username", user.getUsername()).header(AUTH, bearer(user)))
                .andExpect(status().isOk());
    }

    @Test
    void projectByIdResolves() throws Exception {
        User user = saveUser("USER");
        Project project = saveProject();
        mvc.perform(get("/api/v1/projects/{id}", project.getId()).header(AUTH, bearer(user)))
                .andExpect(status().isOk());
    }

    @Test
    void registrationIsPublicOnlyForPost() throws Exception {
        // GET /users needs a login, POST /users (register) does not
        mvc.perform(get("/api/v1/users")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/users").contentType(JSON).content("{}")).andExpect(status().isBadRequest());
    }

    @Test
    void oldVerbStyleRoutesAreGone() throws Exception {
        User user = saveUser("USER");
        String token = bearer(user);
        mvc.perform(get("/api/v1/users/public/get-all-users").header(AUTH, token)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/projects/public/get-all-projects").header(AUTH, token)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/ping/check").header(AUTH, token)).andExpect(status().isNotFound());
    }
}
