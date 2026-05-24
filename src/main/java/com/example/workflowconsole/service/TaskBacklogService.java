package com.example.workflowconsole.service;

import com.example.workflowconsole.domain.WorkItem;
import com.example.workflowconsole.domain.WorkStatus;
import com.example.workflowconsole.domain.WorkType;
import com.example.workflowconsole.store.WorkspaceStore;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class TaskBacklogService {

    private final WorkspaceStore workspaceStore;
    private final ProjectRegistry projectRegistry;
    private final MemberDirectory memberDirectory;

    public TaskBacklogService(WorkspaceStore workspaceStore, ProjectRegistry projectRegistry, MemberDirectory memberDirectory) {
        this.workspaceStore = workspaceStore;
        this.projectRegistry = projectRegistry;
        this.memberDirectory = memberDirectory;
    }

    public WorkItem createWorkItem(String projectId, String title, WorkType type, String ownerId, int estimatedHours, LocalDate dueDate) {
        projectRegistry.getProject(projectId);
        memberDirectory.getMember(ownerId);
        WorkItem workItem = new WorkItem(projectId, title, type, ownerId, estimatedHours, dueDate);
        if (dueDate.isAfter(LocalDate.now())) {
            workItem.setStatus(WorkStatus.READY);
        }
        workspaceStore.saveWorkItem(workItem);
        projectRegistry.attachWorkItem(projectId, workItem.getId());
        return workItem;
    }

    public WorkItem getWorkItem(String workItemId) {
        return workspaceStore.findWorkItem(workItemId)
                .orElseThrow(() -> new IllegalArgumentException("Work item not found: " + workItemId));
    }

    public List<WorkItem> listForProject(String projectId) {
        return projectRegistry.getProject(projectId).getWorkItemIds().stream()
                .map(this::getWorkItem)
                .sorted(Comparator.comparing(WorkItem::getDueDate).thenComparing(WorkItem::getTitle))
                .toList();
    }

    public void startWorkItem(String workItemId) {
        WorkItem workItem = getWorkItem(workItemId);
        if (workItem.getStatus() == WorkStatus.DONE) {
            return;
        }
        workItem.setStatus(WorkStatus.IN_PROGRESS);
    }

    public void markBlocked(String workItemId) {
        WorkItem workItem = getWorkItem(workItemId);
        if (workItem.getStatus() != WorkStatus.DONE) {
            workItem.setStatus(WorkStatus.BLOCKED);
        }
    }

    public void markReady(String workItemId) {
        WorkItem workItem = getWorkItem(workItemId);
        if (workItem.getStatus() != WorkStatus.DONE) {
            workItem.setStatus(WorkStatus.READY);
        }
    }

    public void completeWorkItem(String workItemId, int actualHours) {
        WorkItem workItem = getWorkItem(workItemId);
        if (actualHours > 0) {
            workItem.addActualHours(actualHours);
        }
        workItem.setStatus(WorkStatus.DONE);
    }
}
