package com.snippet.gig;

import com.snippet.gig.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ValidationTest extends AbstractIntegrationTest {

    private User admin;
    private User manager;

    @BeforeEach
    void setUpData() {
        admin = saveUser("ADMIN");
        manager = saveUser("MANAGER");
    }

    private ResultActions createTask(Map<String, Object> body) throws Exception {
        return mvc.perform(post("/api/v1/tasks/private/create-task")
                .header(AUTH, bearer(manager))
                .contentType(JSON)
                .content(json(body)));
    }

    private ResultActions createProject(Map<String, Object> body) throws Exception {
        return mvc.perform(post("/api/v1/projects/private/create-project")
                .header(AUTH, bearer(admin))
                .contentType(JSON)
                .content(json(body)));
    }

    private Map<String, Object> validProjectBody() {
        Map<String, Object> body = new HashMap<>();
        body.put("name", unique("proj"));
        body.put("description", "A project");
        body.put("startDate", "2030-01-01");
        body.put("endDate", "2030-02-01");
        return body;
    }

    @Test
    void validTaskIsAccepted() throws Exception {
        createTask(validTaskBody()).andExpect(status().is2xxSuccessful());
    }

    @Test
    void taskWithoutPriorityIsAcceptedWithDefault() throws Exception {
        Map<String, Object> body = validTaskBody();
        body.remove("priority");
        createTask(body).andExpect(status().is2xxSuccessful());
    }

    @Test
    void taskWithoutDueDateIsRejected() throws Exception {
        Map<String, Object> body = validTaskBody();
        body.remove("dueDate");
        createTask(body).andExpect(status().isBadRequest());
    }

    @Test
    void taskWithPastDueDateIsRejected() throws Exception {
        Map<String, Object> body = validTaskBody();
        body.put("dueDate", "2001-01-01T10:00:00");
        createTask(body).andExpect(status().isBadRequest());
    }

    @Test
    void taskWithBlankTitleIsRejected() throws Exception {
        Map<String, Object> body = validTaskBody();
        body.put("title", "   ");
        createTask(body).andExpect(status().isBadRequest());
    }

    @Test
    void taskWithTooLongTitleIsRejected() throws Exception {
        Map<String, Object> body = validTaskBody();
        body.put("title", "x".repeat(151));
        createTask(body).andExpect(status().isBadRequest());
    }

    @Test
    void validProjectIsAccepted() throws Exception {
        createProject(validProjectBody()).andExpect(status().is2xxSuccessful());
    }

    @Test
    void projectEndingBeforeItStartsIsRejected() throws Exception {
        Map<String, Object> body = validProjectBody();
        body.put("startDate", "2030-02-01");
        body.put("endDate", "2030-01-01");
        createProject(body).andExpect(status().isBadRequest());
    }

    @Test
    void projectWithBlankNameIsRejected() throws Exception {
        Map<String, Object> body = validProjectBody();
        body.put("name", " ");
        createProject(body).andExpect(status().isBadRequest());
    }

    @Test
    void userUpdateWithoutNameIsRejected() throws Exception {
        User user = saveUser("USER");
        mvc.perform(put("/api/v1/users/public/update-user")
                        .param("userId", String.valueOf(user.getId()))
                        .header(AUTH, bearer(user))
                        .contentType(JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void userCannotUpdateSomeoneElsesProfile() throws Exception {
        User user = saveUser("USER");
        User victim = saveUser("USER");
        mvc.perform(put("/api/v1/users/public/update-user")
                        .param("userId", String.valueOf(victim.getId()))
                        .header(AUTH, bearer(user))
                        .contentType(JSON)
                        .content(json(Map.of("name", "Hacked"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void changePasswordEnforcesMinimumLength() throws Exception {
        User user = saveUser("USER");
        mvc.perform(put("/api/v1/users/public/change-password")
                        .header(AUTH, bearer(user))
                        .contentType(JSON)
                        .content(json(Map.of("oldPassword", PASSWORD, "newPassword", "short"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void changePasswordRejectsWrongOldPassword() throws Exception {
        User user = saveUser("USER");
        mvc.perform(put("/api/v1/users/public/change-password")
                        .header(AUTH, bearer(user))
                        .contentType(JSON)
                        .content(json(Map.of("oldPassword", "not-the-password", "newPassword", "BrandNewPass1"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void changePasswordWorksForTheLoggedInUser() throws Exception {
        User user = saveUser("USER");
        mvc.perform(put("/api/v1/users/public/change-password")
                        .header(AUTH, bearer(user))
                        .contentType(JSON)
                        .content(json(Map.of("oldPassword", PASSWORD, "newPassword", "BrandNewPass1"))))
                .andExpect(status().isOk());

        loginRequest(user.getUsername(), "BrandNewPass1").andExpect(status().isOk());
        loginRequest(user.getUsername(), PASSWORD).andExpect(status().isUnauthorized());
    }
}
