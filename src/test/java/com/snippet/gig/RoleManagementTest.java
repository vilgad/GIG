package com.snippet.gig;

import com.snippet.gig.entity.User;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RoleManagementTest extends AbstractIntegrationTest {

    private org.springframework.test.web.servlet.ResultActions assignRole(User caller, User target, String role)
            throws Exception {
        return mvc.perform(put("/api/v1/users/private/assign-role")
                .param("userId", String.valueOf(target.getId()))
                .param("role", role)
                .header(AUTH, bearer(caller)));
    }

    @Test
    void plainUserCannotAssignRoles() throws Exception {
        assignRole(saveUser("USER"), saveUser("USER"), "MANAGER").andExpect(status().isForbidden());
    }

    @Test
    void managerCannotAssignRoles() throws Exception {
        assignRole(saveUser("MANAGER"), saveUser("USER"), "MANAGER").andExpect(status().isForbidden());
    }

    @Test
    void adminCanPromoteUserToManager() throws Exception {
        User admin = saveUser("ADMIN");
        User target = saveUser("USER");

        assignRole(admin, target, "MANAGER").andExpect(status().is2xxSuccessful());

        mvc.perform(post("/api/v1/tasks/private/create-task")
                        .header(AUTH, bearer(target))
                        .contentType(JSON)
                        .content(json(validTaskBody())))
                .andExpect(status().is2xxSuccessful());
    }

    @Test
    void adminRoleCannotBeGrantedThroughApi() throws Exception {
        assignRole(saveUser("ADMIN"), saveUser("USER"), "ADMIN").andExpect(status().isBadRequest());
    }

    @Test
    void roleOfAnAdminCannotBeChanged() throws Exception {
        assignRole(saveUser("ADMIN"), saveUser("ADMIN"), "USER").andExpect(status().isBadRequest());
    }
}
