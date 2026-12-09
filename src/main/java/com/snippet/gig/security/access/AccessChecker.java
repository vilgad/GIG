package com.snippet.gig.security.access;

import com.snippet.gig.entity.Project;
import com.snippet.gig.repository.ProjectRepository;
import com.snippet.gig.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component("accessChecker")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccessChecker {
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;

    public boolean canManageProject(Long projectId, Authentication auth) {
        if (isAdmin(auth)) return true;
        return projectRepository.findById(projectId)
                .map(p -> isMember(p, auth.getName()))
                .orElse(true);
    }

    public boolean canManageTask(Long taskId, Authentication auth) {
        if (isAdmin(auth)) return true;
        return taskRepository.findById(taskId)
                .map(t -> t.getProject() == null || isMember(t.getProject(), auth.getName()))
                .orElse(true);
    }

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private boolean isMember(Project project, String username) {
        return project.getUsers().stream().anyMatch(u -> u.getUsername().equals(username));
    }
}
