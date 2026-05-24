package com.example.workflowconsole.service;

import com.example.workflowconsole.domain.Project;
import com.example.workflowconsole.domain.WorkItem;
import com.example.workflowconsole.domain.WorkStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ProgressAnalyticsService {

    private final ProjectRegistry projectRegistry;
    private final TaskBacklogService taskBacklogService;
    private final DependencyPlanner dependencyPlanner;

    public ProgressAnalyticsService(ProjectRegistry projectRegistry,
                                    TaskBacklogService taskBacklogService,
                                    DependencyPlanner dependencyPlanner) {
        this.projectRegistry = projectRegistry;
        this.taskBacklogService = taskBacklogService;
        this.dependencyPlanner = dependencyPlanner;
    }

    public ProjectHealthSnapshot buildSnapshot(String projectId) {
        Project project = projectRegistry.getProject(projectId);
        List<WorkItem> workItems = taskBacklogService.listForProject(projectId);
        int doneCount = (int) workItems.stream().filter(item -> item.getStatus() == WorkStatus.DONE).count();
        int blockedCount = (int) workItems.stream().filter(item -> item.getStatus() == WorkStatus.BLOCKED).count();
        int inProgressCount = (int) workItems.stream().filter(item -> item.getStatus() == WorkStatus.IN_PROGRESS).count();
        int readyCount = (int) workItems.stream().filter(item -> item.getStatus() == WorkStatus.READY).count();
        int totalEstimatedHours = workItems.stream().mapToInt(WorkItem::getEstimatedHours).sum();
        int totalActualHours = workItems.stream().mapToInt(WorkItem::getActualHours).sum();
        long dueSoonCount = workItems.stream()
                .filter(item -> item.getStatus() != WorkStatus.DONE)
                .filter(item -> !item.getDueDate().isAfter(LocalDate.now().plusDays(3)))
                .count();
        long dependencyRiskCount = workItems.stream()
                .filter(item -> item.getStatus() != WorkStatus.DONE)
                .filter(item -> dependencyPlanner.countOpenDependencies(item) > 0)
                .count();
        double completionRate = workItems.isEmpty() ? 0.0 : (doneCount * 100.0) / workItems.size();
        return new ProjectHealthSnapshot(
                project.getName(),
                workItems.size(),
                doneCount,
                inProgressCount,
                readyCount,
                blockedCount,
                totalEstimatedHours,
                totalActualHours,
                dueSoonCount,
                dependencyRiskCount,
                completionRate
        );
    }

    public record ProjectHealthSnapshot(
            String projectName,
            int totalItems,
            int doneCount,
            int inProgressCount,
            int readyCount,
            int blockedCount,
            int totalEstimatedHours,
            int totalActualHours,
            long dueSoonCount,
            long dependencyRiskCount,
            double completionRate
    ) {
    }
}
