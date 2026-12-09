package com.snippet.gig;

import com.snippet.gig.entity.Project;
import com.snippet.gig.entity.Task;
import com.snippet.gig.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Manager sirf apne project ke tasks chala sakta hai. Bina-project wale (orphan) tasks
 * abhi sab managers ke liye khule hain (documented limitation).
 */
class TaskOwnershipTest extends AbstractIntegrationTest {

    private User admin;
    private User manager;
    private Project ownProject;
    private Project otherProject;
    private Task ownTask;
    private Task otherTask;
    private Task orphanTask;

    @BeforeEach
    void setUpData() throws Exception {
        admin = saveUser("ADMIN");
        manager = saveUser("MANAGER");
        ownProject = saveProject();
        otherProject = saveProject();
        addMember(ownProject, manager, admin);
        ownTask = saveTask(ownProject);
        otherTask = saveTask(otherProject);
        orphanTask = saveTask(null);
    }

    private ResultActions updateTask(Task task, User caller) throws Exception {
        return updateTask(String.valueOf(task.getId()), caller);
    }

    private ResultActions updateTask(String taskId, User caller) throws Exception {
        return mvc.perform(put("/api/v1/tasks/{taskId}", taskId)
                .header(AUTH, bearer(caller))
                .contentType(JSON)
                .content(json(Map.of(
                        "title", "Updated title",
                        "description", "Updated description",
                        "dueDate", "2099-06-01T10:00:00",
                        "priority", "High",
                        "status", "In Progress"))));
    }

    @Test
    void managerCanUpdateTaskInOwnProject() throws Exception {
        updateTask(ownTask, manager).andExpect(status().isOk());
    }

    @Test
    void managerCannotUpdateTaskInAnotherProject() throws Exception {
        updateTask(otherTask, manager).andExpect(status().isForbidden());
    }

    @Test
    void managerCanUpdateOrphanTask() throws Exception {
        updateTask(orphanTask, manager).andExpect(status().isOk());
    }

    @Test
    void adminCanUpdateAnyTask() throws Exception {
        updateTask(otherTask, admin).andExpect(status().isOk());
    }

    @Test
    void missingTaskIsNotFoundNotForbidden() throws Exception {
        updateTask("999999999", manager).andExpect(status().isNotFound());
    }

    @Test
    void managerCannotAddThemselvesToAnotherProject() throws Exception {
        mvc.perform(put("/api/v1/projects/{projectId}/users/{userId}", otherProject.getId(), manager.getId())
                        .header(AUTH, bearer(manager)))
                .andExpect(status().isForbidden());
    }

    @Test
    void managerCanAddSomeoneToOwnProject() throws Exception {
        User newcomer = saveUser("USER");
        mvc.perform(put("/api/v1/projects/{projectId}/users/{userId}", ownProject.getId(), newcomer.getId())
                        .header(AUTH, bearer(manager)))
                .andExpect(status().isOk());
    }

    @Test
    void managerCannotPullTaskIntoAnotherProject() throws Exception {
        mvc.perform(put("/api/v1/tasks/{taskId}/project/{projectId}", orphanTask.getId(), otherProject.getId())
                        .header(AUTH, bearer(manager)))
                .andExpect(status().isForbidden());
    }

    @Test
    void managerCanMoveOrphanTaskIntoOwnProject() throws Exception {
        mvc.perform(put("/api/v1/tasks/{taskId}/project/{projectId}", orphanTask.getId(), ownProject.getId())
                        .header(AUTH, bearer(manager)))
                .andExpect(status().isOk());
    }

    @Test
    void managerCannotUpdateAnotherProject() throws Exception {
        mvc.perform(put("/api/v1/projects/{id}", otherProject.getId())
                        .header(AUTH, bearer(manager))
                        .contentType(JSON)
                        .content(json(Map.of("description", "hijacked"))))
                .andExpect(status().isForbidden());
    }
}
