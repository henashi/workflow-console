package com.example.workflowconsole.service;

import com.example.workflowconsole.domain.WorkItem;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class SnapshotExporter {

    private final ProgressAnalyticsService progressAnalyticsService;
    private final TaskBacklogService taskBacklogService;
    private final PriorityEngine priorityEngine;

    public SnapshotExporter(ProgressAnalyticsService progressAnalyticsService,
                            TaskBacklogService taskBacklogService,
                            PriorityEngine priorityEngine) {
        this.progressAnalyticsService = progressAnalyticsService;
        this.taskBacklogService = taskBacklogService;
        this.priorityEngine = priorityEngine;
    }

    public Path exportProjectSnapshot(String projectId) {
        ProgressAnalyticsService.ProjectHealthSnapshot snapshot = progressAnalyticsService.buildSnapshot(projectId);
        List<WorkItem> rankedItems = priorityEngine.rankProjectBacklog(projectId);
        Path outputDirectory = Path.of("runtime-data");
        Path outputFile = outputDirectory.resolve("project-snapshot.txt");
        StringBuilder builder = new StringBuilder();
        builder.append("Snapshot generated at: ")
                .append(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .append(System.lineSeparator())
                .append("Project: ").append(snapshot.projectName()).append(System.lineSeparator())
                .append("Total items: ").append(snapshot.totalItems()).append(System.lineSeparator())
                .append("Completed: ").append(snapshot.doneCount()).append(System.lineSeparator())
                .append("In progress: ").append(snapshot.inProgressCount()).append(System.lineSeparator())
                .append("Ready: ").append(snapshot.readyCount()).append(System.lineSeparator())
                .append("Blocked: ").append(snapshot.blockedCount()).append(System.lineSeparator())
                .append("Estimated hours: ").append(snapshot.totalEstimatedHours()).append(System.lineSeparator())
                .append("Actual hours: ").append(snapshot.totalActualHours()).append(System.lineSeparator())
                .append(System.lineSeparator())
                .append("Priority backlog:").append(System.lineSeparator());
        for (WorkItem workItem : rankedItems) {
            builder.append("- ")
                    .append(workItem.getTitle())
                    .append(" | status=").append(workItem.getStatus())
                    .append(" | score=").append(priorityEngine.score(workItem))
                    .append(" | due=").append(workItem.getDueDate())
                    .append(System.lineSeparator());
        }
        try {
            Files.createDirectories(outputDirectory);
            Files.writeString(outputFile, builder.toString());
            return outputFile;
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to export snapshot", exception);
        }
    }

    public List<WorkItem> allProjectItems(String projectId) {
        return taskBacklogService.listForProject(projectId);
    }
}
