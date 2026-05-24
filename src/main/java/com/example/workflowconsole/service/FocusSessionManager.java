package com.example.workflowconsole.service;

import com.example.workflowconsole.domain.FocusSession;
import com.example.workflowconsole.domain.WorkItem;
import com.example.workflowconsole.domain.WorkStatus;
import com.example.workflowconsole.store.WorkspaceStore;
import org.springframework.stereotype.Service;

@Service
public class FocusSessionManager {

    private final WorkspaceStore workspaceStore;
    private final TaskBacklogService taskBacklogService;
    private final MemberDirectory memberDirectory;
    private final DependencyPlanner dependencyPlanner;

    public FocusSessionManager(WorkspaceStore workspaceStore,
                               TaskBacklogService taskBacklogService,
                               MemberDirectory memberDirectory,
                               DependencyPlanner dependencyPlanner) {
        this.workspaceStore = workspaceStore;
        this.taskBacklogService = taskBacklogService;
        this.memberDirectory = memberDirectory;
        this.dependencyPlanner = dependencyPlanner;
    }

    public FocusSession startSession(String workItemId, String memberId, int plannedMinutes) {
        memberDirectory.getMember(memberId);
        WorkItem workItem = taskBacklogService.getWorkItem(workItemId);
        if (!dependencyPlanner.dependenciesResolved(workItem)) {
            throw new IllegalStateException("Cannot start a blocked work item: " + workItem.getTitle());
        }
        if (workItem.getStatus() == WorkStatus.READY || workItem.getStatus() == WorkStatus.BACKLOG) {
            taskBacklogService.startWorkItem(workItemId);
        }
        FocusSession focusSession = new FocusSession(workItemId, memberId, plannedMinutes);
        return workspaceStore.saveFocusSession(focusSession);
    }

    public FocusSession completeSession(String sessionId, int completedMinutes) {
        FocusSession focusSession = workspaceStore.findFocusSession(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Focus session not found: " + sessionId));
        focusSession.complete(completedMinutes);
        WorkItem workItem = taskBacklogService.getWorkItem(focusSession.getWorkItemId());
        int roundedHours = Math.max(1, completedMinutes / 60);
        workItem.addActualHours(roundedHours);
        if (workItem.getActualHours() >= workItem.getEstimatedHours()) {
            workItem.setStatus(WorkStatus.DONE);
        } else {
            workItem.setStatus(WorkStatus.IN_PROGRESS);
        }
        return focusSession;
    }
}
