package com.snippet.gig.controller;

import com.snippet.gig.dto.TaskDto;
import com.snippet.gig.entity.Comment;
import com.snippet.gig.entity.Project;
import com.snippet.gig.entity.Task;
import com.snippet.gig.entity.User;
import com.snippet.gig.enums.Priority;
import com.snippet.gig.enums.Status;
import com.snippet.gig.request.CreateTaskRequest;
import com.snippet.gig.request.UpdateTaskRequest;
import com.snippet.gig.response.ApiResponse;
import com.snippet.gig.service.task.ITaskService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/tasks")
@Tag(name = "Task APIs")
public class TaskController {
    private final ITaskService taskService;

    @Autowired
    public TaskController(ITaskService taskService) {
        this.taskService = taskService;
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse> createTask(
            @Valid @RequestBody CreateTaskRequest request) {
        Task task = taskService.createTask(request);
        TaskDto taskDto = taskService.convertTasktoTaskDto(task);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Task Created Successfully",
                        taskDto
                ));
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<ApiResponse> getTaskById(
            @PathVariable Long taskId) {
        Task task = taskService.getTaskById(taskId);
        TaskDto taskDto = taskService.convertTasktoTaskDto(task);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Task Created Successfully",
                        taskDto
                ));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN') and @accessChecker.canManageTask(#taskId, authentication)")
    @PutMapping("/{taskId}")
    public ResponseEntity<ApiResponse> updateTask(
            @Valid @RequestBody UpdateTaskRequest request,
            @PathVariable Long taskId) {
        taskService.updateTask(request, taskId);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Task updated Successfully",
                        null
                ));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN') and @accessChecker.canManageTask(#taskId, authentication)")
    @PutMapping("/{taskId}/status")
    public ResponseEntity<ApiResponse> updateStatus(
            @PathVariable Long taskId,
            @RequestParam String status) {
        taskService.updateStatus(taskId, status);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Task status updated Successfully",
                        null
                ));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN') and @accessChecker.canManageTask(#taskId, authentication)")
    @PutMapping("/{taskId}/priority")
    public ResponseEntity<ApiResponse> updatePriority(
            @PathVariable Long taskId,
            @RequestParam String priority) {
        taskService.updatePriority(taskId, priority);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Task priority updated Successfully",
                        null
                ));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN') and @accessChecker.canManageTask(#taskId, authentication)")
    @DeleteMapping("/{taskId}/users")
    public ResponseEntity<ApiResponse> unassignAllUsers(
            @PathVariable Long taskId) {
        taskService.deleteTask(taskId);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Task deleted Successfully",
                        null
                ));
    }

    @GetMapping("/{taskId}/users")
    public ResponseEntity<ApiResponse> getUsersAssigned(
            @PathVariable Long taskId) {
        List<User> users = taskService.getUsersAssigned(taskId);
        return ResponseEntity.ok(
                new ApiResponse(
                        "All assigned users",
                        users
                ));
    }

    @GetMapping("/{taskId}/project")
    public ResponseEntity<ApiResponse> getProject(
            @PathVariable Long taskId) {
        Project project = taskService.getProject(taskId);
        return ResponseEntity.ok(
                new ApiResponse(
                        "project assigned",
                        project
                ));
        }

    @GetMapping
    public ResponseEntity<ApiResponse> getAllTasks() {
        List<Task> tasks = taskService.getAllTasks();
        return ResponseEntity.ok(new ApiResponse(
                "All tasks successfully fetched",
                tasks
        ));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN') and @accessChecker.canManageTask(#taskId, authentication)")
    @PutMapping("/{taskId}/users/{userId}")
    public ResponseEntity<ApiResponse> assignTaskToUser(
            @PathVariable Long taskId,
            @PathVariable Long userId) {
        taskService.assignTaskToUser(taskId, userId);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Success! User will be notified via email",
                        null
                ));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN') and @accessChecker.canManageTask(#taskId, authentication) and @accessChecker.canManageProject(#projectId, authentication)")
    @PutMapping("/{taskId}/project/{projectId}")
    public ResponseEntity<ApiResponse> assignProjectToTask(
            @PathVariable Long projectId,
            @PathVariable Long taskId) {
        taskService.assignProjectToTask(projectId,taskId);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Success",
                        null
                ));
    }
}
