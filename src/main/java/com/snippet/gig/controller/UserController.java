package com.snippet.gig.controller;

import com.snippet.gig.dto.UserDto;
import com.snippet.gig.entity.Comment;
import com.snippet.gig.entity.Project;
import com.snippet.gig.entity.Task;
import com.snippet.gig.entity.User;
import com.snippet.gig.enums.Status;
import com.snippet.gig.request.ChangePasswordRequest;
import com.snippet.gig.request.CreateUserRequest;
import com.snippet.gig.request.UpdateUserRequest;
import com.snippet.gig.response.ApiResponse;
import com.snippet.gig.service.user.IUserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("${api.prefix}/users")
@Tag(name = "User APIs")
public class UserController {
    private final IUserService userService;

    @Autowired
    public UserController(IUserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse> getUserById(
            @PathVariable Long userId
    ) {
        User user = userService.getUserById(userId);
        UserDto userDto = userService.convertUserToDto(user);
        return ResponseEntity.ok(
                new ApiResponse(
                        "User Fetched Successfully",
                        userDto
                ));
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createUser(
            @RequestBody @Valid CreateUserRequest request
    ) {
        User user = userService.createUser(request);
        UserDto userDto = userService.convertUserToDto(user);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Create User Success! user will receive an email with login credentials",
                        userDto
                ));
    }

    @PreAuthorize("hasRole('ADMIN') or #userId == principal.user.id")
    @PutMapping("/{userId}")
    public ResponseEntity<ApiResponse> updateUser(
            @RequestBody @Valid UpdateUserRequest request,
            @PathVariable Long userId
    ) {
        User user = userService.updateUserDetails(request, userId);
        UserDto userDto = userService.convertUserToDto(user);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Update User Success!",
                        userDto
                ));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN','USER')")
    @PutMapping("/me/telegram-chat")
    public ResponseEntity<ApiResponse> updateTelegramChatId(
            Authentication authentication
    ) {
        User user = userService.updateTelegramChatId(authentication.getName());

        return ResponseEntity.ok(
                new ApiResponse(
                        "Telegram chat id updated Successfully!",
                        user
                ));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{userId}")
    public ResponseEntity<ApiResponse> deleteUser(
            @PathVariable Long userId
    ) {
        userService.deleteUser(userId);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Delete User Success! User will receive an email with account deletion confirmation",
                        null
                ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(
                new ApiResponse(
                        "All Users Fetched successfully",
                        users
                ));
    }

    @GetMapping("/by-email")
    public ResponseEntity<ApiResponse> getUserByEmail(
            @RequestParam String email
    ) {
        User user = userService.getUserByEmail(email);
        UserDto userDto = userService.convertUserToDto(user);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Success",
                        userDto
                ));
    }

    @GetMapping("/by-username")
    public ResponseEntity<ApiResponse> getUserByUsername(
            @RequestParam String username
    ) {
        User user = userService.getUserByUsername(username);
        UserDto userDto = userService.convertUserToDto(user);
        return ResponseEntity.ok(
                new ApiResponse(
                        "User found!",
                        userDto
                ));
    }

   /* @GetMapping("/getUsersByRole")
    public ResponseEntity<ApiResponse> getUsersByRole(
            @RequestParam String role
    ) {
        List<User> users = userService.getUsersByRole(role);
        return ResponseEntity.ok(new ApiResponse("Users found!", users));
        *//*try {
            List<User> users = userService.getUsersByRole(role);
            return ResponseEntity.ok(new ApiResponse("Users found!", users));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.status(INTERNAL_SERVER_ERROR).body(new ApiResponse(e.getMessage(), null));
        }*//*
    }*/

    @GetMapping("/{userId}/tasks")
    public ResponseEntity<ApiResponse> getUserTasks(
            @PathVariable Long userId
    ) {
        List<Task> tasks = userService.getUserTasks(userId);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Users Tasks fetched successfully",
                        tasks
                ));
    }

    @GetMapping("/{userId}/projects")
    public ResponseEntity<ApiResponse> getUserProjects(
            @PathVariable Long userId
    ) {
        List<Project> projects = userService.getUserProjects(userId);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Users Projects fetched successfully",
                        projects
                ));
    }

    @GetMapping("/{userId}/kanban")
    public ResponseEntity<ApiResponse> getKanbanBoard(
            @PathVariable Long userId
    ) {
        Map<Status, List<Task>> kanbanBoard = userService.getKanbanBoard(userId);
        return ResponseEntity.ok(
                new ApiResponse(
                        "kanban board generated successfully",
                        kanbanBoard
                ));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{userId}/tasks")
    public ResponseEntity<ApiResponse> deleteAllUserTasks(
            @PathVariable Long userId
    ) {
        userService.deleteUsersAllTasks(userId);
        return ResponseEntity.ok(
                new ApiResponse(
                        "All Tasks removed!",
                        null
                ));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN') and @accessChecker.canManageTask(#taskId, authentication)")
    @DeleteMapping("/{userId}/tasks/{taskId}")
    public ResponseEntity<ApiResponse> deleteAllUserTasks(
            @PathVariable Long userId,
            @PathVariable Long taskId
    ) {
        userService.deleteUserTask(userId, taskId);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Task removed Successfully",
                        null
                ));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'USER')")
    @PutMapping("/me/password")
    public ResponseEntity<ApiResponse> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication
    ) {
        userService.changePassword(request, authentication.getName());

        return ResponseEntity.ok(
                new ApiResponse(
                        "Password changed Successfully! User will receive an email with confirmation",
                        null
                ));
    }

    @GetMapping("/{username}/mentioned-comments")
    public ResponseEntity<ApiResponse> getMentionedComments(
            @PathVariable String username
    ) {
        List<Comment> comments = userService.getMentionedComments(username);
        return ResponseEntity.ok(
                new ApiResponse(
                        "comment Created Successfully",
                        comments
                ));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{userId}/role")
    public ResponseEntity<ApiResponse> assignRole(@PathVariable Long userId, @RequestParam String role) {
        User user = userService.assignRole(userId, role);
        return ResponseEntity.ok(new ApiResponse("Role updated successfully", userService.convertUserToDto(user)));
    }
}
