package com.example.workflowconsole.service;

import com.example.workflowconsole.domain.WorkItem;
import com.example.workflowconsole.domain.WorkStatus;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class DependencyPlanner {

    private final TaskBacklogService taskBacklogService;

    public DependencyPlanner(TaskBacklogService taskBacklogService) {
        this.taskBacklogService = taskBacklogService;
    }

    public void linkDependency(String workItemId, String dependencyId) {
        WorkItem workItem = taskBacklogService.getWorkItem(workItemId);
        taskBacklogService.getWorkItem(dependencyId);
        if (workItemId.equals(dependencyId)) {
            throw new IllegalArgumentException("A work item cannot depend on itself");
        }
        workItem.getDependencyIds().add(dependencyId);
        if (hasCycle(workItemId, new HashSet<>(), new HashSet<>())) {
            workItem.getDependencyIds().remove(dependencyId);
            throw new IllegalArgumentException("Circular dependency detected for " + workItemId);
        }
    }

    public boolean dependenciesResolved(WorkItem workItem) {
        return workItem.getDependencyIds().stream()
                .map(taskBacklogService::getWorkItem)
                .allMatch(item -> item.getStatus() == WorkStatus.DONE);
    }

    public int countOpenDependencies(WorkItem workItem) {
        return (int) workItem.getDependencyIds().stream()
                .map(taskBacklogService::getWorkItem)
                .filter(item -> item.getStatus() != WorkStatus.DONE)
                .count();
    }

    public void refreshBlockerState(String workItemId) {
        WorkItem workItem = taskBacklogService.getWorkItem(workItemId);
        if (workItem.getStatus() == WorkStatus.DONE) {
            return;
        }
        if (dependenciesResolved(workItem)) {
            taskBacklogService.markReady(workItemId);
        } else {
            taskBacklogService.markBlocked(workItemId);
        }
    }

    private boolean hasCycle(String workItemId, Set<String> visiting, Set<String> visited) {
        if (visited.contains(workItemId)) {
            return false;
        }
        if (!visiting.add(workItemId)) {
            return true;
        }
        WorkItem workItem = taskBacklogService.getWorkItem(workItemId);
        for (String dependencyId : workItem.getDependencyIds()) {
            if (hasCycle(dependencyId, visiting, visited)) {
                return true;
            }
        }
        visiting.remove(workItemId);
        visited.add(workItemId);
        return false;
    }
}
