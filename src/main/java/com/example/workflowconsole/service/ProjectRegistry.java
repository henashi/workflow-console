package com.example.workflowconsole.service;

import com.example.workflowconsole.domain.Project;
import com.example.workflowconsole.store.WorkspaceStore;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class ProjectRegistry {

    private final WorkspaceStore workspaceStore;

    public ProjectRegistry(WorkspaceStore workspaceStore) {
        this.workspaceStore = workspaceStore;
    }

    public Project createProject(String name, String objective, LocalDate kickOffDate) {
        Project project = new Project(name, objective, kickOffDate);
        return workspaceStore.saveProject(project);
    }

    public Project getProject(String projectId) {
        return workspaceStore.findProject(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + projectId));
    }

    public void attachMember(String projectId, String memberId) {
        getProject(projectId).getMemberIds().add(memberId);
    }

    public void attachWorkItem(String projectId, String workItemId) {
        getProject(projectId).getWorkItemIds().add(workItemId);
    }

    public List<Project> listProjects() {
        return workspaceStore.allProjects().stream()
                .sorted(Comparator.comparing(Project::getKickOffDate).reversed())
                .toList();
    }
}
