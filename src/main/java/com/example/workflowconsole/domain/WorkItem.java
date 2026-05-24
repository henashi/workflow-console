package com.example.workflowconsole.domain;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

public class WorkItem {

    private final String id;
    private final String projectId;
    private final String title;
    private final WorkType type;
    private final String ownerId;
    private final LocalDate createdDate;
    private final LocalDate dueDate;
    private final int estimatedHours;
    private int actualHours;
    private WorkStatus status;
    private final Set<String> dependencyIds = new LinkedHashSet<>();

    public WorkItem(String projectId, String title, WorkType type, String ownerId, int estimatedHours, LocalDate dueDate) {
        this.id = UUID.randomUUID().toString();
        this.projectId = projectId;
        this.title = title;
        this.type = type;
        this.ownerId = ownerId;
        this.estimatedHours = estimatedHours;
        this.dueDate = dueDate;
        this.createdDate = LocalDate.now();
        this.status = WorkStatus.BACKLOG;
    }

    public String getId() {
        return id;
    }

    public String getProjectId() {
        return projectId;
    }

    public String getTitle() {
        return title;
    }

    public WorkType getType() {
        return type;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public int getEstimatedHours() {
        return estimatedHours;
    }

    public int getActualHours() {
        return actualHours;
    }

    public void addActualHours(int hours) {
        this.actualHours += hours;
    }

    public WorkStatus getStatus() {
        return status;
    }

    public void setStatus(WorkStatus status) {
        this.status = status;
    }

    public Set<String> getDependencyIds() {
        return dependencyIds;
    }
}
