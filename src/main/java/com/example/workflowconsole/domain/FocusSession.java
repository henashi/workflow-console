package com.example.workflowconsole.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public class FocusSession {

    private final String id;
    private final String workItemId;
    private final String memberId;
    private final LocalDateTime startedAt;
    private final int plannedMinutes;
    private Integer completedMinutes;

    public FocusSession(String workItemId, String memberId, int plannedMinutes) {
        this.id = UUID.randomUUID().toString();
        this.workItemId = workItemId;
        this.memberId = memberId;
        this.plannedMinutes = plannedMinutes;
        this.startedAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getWorkItemId() {
        return workItemId;
    }

    public String getMemberId() {
        return memberId;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public int getPlannedMinutes() {
        return plannedMinutes;
    }

    public Integer getCompletedMinutes() {
        return completedMinutes;
    }

    public void complete(int completedMinutes) {
        this.completedMinutes = completedMinutes;
    }

    public boolean isCompleted() {
        return completedMinutes != null;
    }
}
