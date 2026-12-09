package com.snippet.gig.controller;

import com.snippet.gig.dto.ProjectDto;
import com.snippet.gig.entity.Project;
import com.snippet.gig.entity.Task;
import com.snippet.gig.entity.User;
import com.snippet.gig.enums.Status;
import com.snippet.gig.request.CreateProjectRequest;
import com.snippet.gig.request.UpdateProjectRequest;
import com.snippet.gig.response.ApiResponse;
import com.snippet.gig.service.project.IProjectService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("${api.prefix}/projects")
@Tag(name = "Project APIs")
public class ProjectController {
    private final IProjectService projectService;

    public ProjectController(IProjectService projectService) {
        this.projectService = projectService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse> createProject(
            @Valid @RequestBody CreateProjectRequest request
    ) {
        Project project = projectService.createProject(request);
        ProjectDto projectDto = projectService.convertProjectToProjectDto(project);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Project Created Successfully",
                        projectDto
                ));
    }

    @PreAuthorize("hasAnyRole('ADMIN','MANAGER') and @accessChecker.canManageProject(#id, authentication)")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateProject(
            @Valid @RequestBody UpdateProjectRequest request,
            @PathVariable Long id
    ) {
        projectService.updateProject(request, id);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Project Updated Successfully",
                        null
                ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getProjectById(
            @PathVariable Long id
    ) {
        Project project = projectService.getProject(id);
        ProjectDto projectDto = projectService.convertProjectToProjectDto(project);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Project fetched Successfully",
                        projectDto
                ));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteProject(
            @PathVariable Long id
    ) {
        projectService.deleteProject(id);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Project deleted Successfully! Emails will be sent to all users assigned to this project",
                        null
                ));
    }

    @GetMapping("/{projectId}/tasks")
    public ResponseEntity<ApiResponse> getTasks(
            @PathVariable Long projectId
    ) {
        List<Task> tasks = projectService.getTasks(projectId);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Project Tasks fetched Successfully",
                        tasks
                ));
    }

    @GetMapping("/{projectId}/users")
    public ResponseEntity<ApiResponse> getUsers(
            @PathVariable Long projectId
    ) {
        List<User> users = projectService.getUsers(projectId);
        return ResponseEntity.ok(
                new ApiResponse(
                        "Users assigned to project fetched Successfully",
                        users
                ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getAll() {
        List<Project> projects = projectService.getAll();
        return ResponseEntity.ok(
                new ApiResponse(
                        "projects fetched Successfully",
                        projects
                ));
    }

    @PreAuthorize("hasAnyRole('ADMIN','MANAGER') and @accessChecker.canManageProject(#projectId, authentication)")
    @PutMapping("/{projectId}/users/{userId}")
    public ResponseEntity<ApiResponse> assignProjectToUser(
            @PathVariable Long projectId,
            @PathVariable Long userId
    ) {
        projectService.assignProjectToUser(projectId, userId);
        return ResponseEntity.ok(
                new ApiResponse(
                        "project assigned to user Successfully! user will receive an email from team",
                        null
                ));
    }

    @GetMapping("/kanban")
    public ResponseEntity<ApiResponse> getKanbanBoard(
            @RequestParam String projectName) {
        Map<Status, List<Task>> data = projectService.getKanbanBoard(projectName);

        return ResponseEntity.ok(
                new ApiResponse(
                        "Success",
                        data
                ));
    }
}
