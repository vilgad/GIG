package com.snippet.gig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.snippet.gig.entity.Project;
import com.snippet.gig.entity.Role;
import com.snippet.gig.entity.Task;
import com.snippet.gig.entity.User;
import com.snippet.gig.enums.Priority;
import com.snippet.gig.enums.Status;
import com.snippet.gig.repository.CommentRepository;
import com.snippet.gig.repository.ProjectRepository;
import com.snippet.gig.repository.RoleRepository;
import com.snippet.gig.repository.TaskRepository;
import com.snippet.gig.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.containers.PostgreSQLContainer;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.profiles.active=test")
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class AbstractIntegrationTest {

    // Ek hi Postgres container saari test classes ke liye (singleton pattern)
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    protected static final String PASSWORD = "Passw0rd!123";
    protected static final String AUTH = HttpHeaders.AUTHORIZATION;
    protected static final MediaType JSON = MediaType.APPLICATION_JSON;

    // Asli SMTP kabhi nahi chalega, aur hum verify kar sakte hain ki mail gayi ya nahi
    @MockitoBean
    protected JavaMailSender mailSender;

    @Autowired protected MockMvc mvc;
    @Autowired protected ObjectMapper objectMapper;
    @Autowired protected UserRepository userRepository;
    @Autowired protected RoleRepository roleRepository;
    @Autowired protected ProjectRepository projectRepository;
    @Autowired protected TaskRepository taskRepository;
    @Autowired protected CommentRepository commentRepository;
    @Autowired protected PasswordEncoder passwordEncoder;

    @BeforeEach
    void seedRoles() {
        for (String name : List.of("ADMIN", "USER", "MANAGER")) {
            if (roleRepository.findByName(name).isEmpty()) {
                roleRepository.save(new Role(name));
            }
        }
    }

    // ---------- helpers ----------

    protected static String unique(String prefix) {
        return prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    protected String json(Object body) throws Exception {
        return objectMapper.writeValueAsString(body);
    }

    protected User saveUser(String roleName) {
        String username = unique("usr");
        User user = new User();
        user.setName("Test " + username);
        user.setUsername(username);
        user.setEmail(username + "@example.com");
        user.setPassword(passwordEncoder.encode(PASSWORD));
        user.addRole(roleRepository.findByName(roleName).orElseThrow());
        return userRepository.save(user);
    }

    // LoginRequest ka "email" field asal mein username hota hai
    protected ResultActions loginRequest(String username, String password) throws Exception {
        return mvc.perform(post("/api/v1/auth/login")
                .contentType(JSON)
                .content(json(Map.of("email", username, "password", password))));
    }

    protected String loginToken(String username) throws Exception {
        MvcResult result = loginRequest(username, PASSWORD).andExpect(status().isOk()).andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).at("/data/token").asText();
    }

    protected String bearer(User user) throws Exception {
        return "Bearer " + loginToken(user.getUsername());
    }

    protected Project saveProject() {
        return projectRepository.save(
                new Project(unique("proj"), "A test project", LocalDate.now(), LocalDate.now().plusDays(30)));
    }

    protected Task saveTask(Project project) {
        Task task = new Task(unique("task"), "A test task", LocalDateTime.now().plusDays(7), Priority.LOW, Status.TODO);
        task.setProject(project);
        task.setUsers(new ArrayList<>());
        return taskRepository.save(task);
    }

    // Membership asli API se banate hain (ADMIN token ke saath), taaki owning side ka tension na ho
    protected void addMember(Project project, User member, User admin) throws Exception {
        mvc.perform(put("/api/v1/projects/private/assign-project-to-user")
                        .param("projectId", String.valueOf(project.getId()))
                        .param("userId", String.valueOf(member.getId()))
                        .header(AUTH, bearer(admin)))
                .andExpect(status().isOk());
    }

    protected Map<String, Object> validTaskBody() {
        Map<String, Object> body = new HashMap<>();
        body.put("title", "Write tests");
        body.put("description", "Cover the main flows");
        body.put("dueDate", "2099-01-01T10:00:00");
        body.put("priority", "High");
        return body;
    }
}
