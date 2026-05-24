package com.example.workflowconsole.service;

import com.example.workflowconsole.domain.TeamMember;
import com.example.workflowconsole.domain.WorkItem;
import com.example.workflowconsole.domain.WorkStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

@Service
public class PriorityEngine {

    private final TaskBacklogService taskBacklogService;
    private final DependencyPlanner dependencyPlanner;
    private final MemberDirectory memberDirectory;

    public PriorityEngine(TaskBacklogService taskBacklogService, DependencyPlanner dependencyPlanner, MemberDirectory memberDirectory) {
        this.taskBacklogService = taskBacklogService;
        this.dependencyPlanner = dependencyPlanner;
        this.memberDirectory = memberDirectory;
    }

    public int score(WorkItem workItem) {
        int score = 0;
        long daysToDue = ChronoUnit.DAYS.between(LocalDate.now(), workItem.getDueDate());
        if (daysToDue <= 1) {
            score += 50;
        } else if (daysToDue <= 3) {
            score += 35;
        } else {
            score += 20;
        }
        score += switch (workItem.getType()) {
            case AUTOMATION -> 18;
            case DEVELOPMENT -> 16;
            case TESTING -> 14;
            case PLANNING -> 10;
            case DOCUMENTATION -> 8;
        };
        score += Math.max(4, 20 - workItem.getEstimatedHours());
        score += switch (workItem.getStatus()) {
            case IN_PROGRESS -> 15;
            case READY -> 10;
            case BACKLOG -> 5;
            case BLOCKED -> -20;
            case DONE -> -100;
        };
        score -= dependencyPlanner.countOpenDependencies(workItem) * 12;
        TeamMember member = memberDirectory.getMember(workItem.getOwnerId());
        if (member.getWeeklyCapacityHours() >= workItem.getEstimatedHours()) {
            score += 8;
        }
        return score;
    }

    public List<WorkItem> rankProjectBacklog(String projectId) {
        return taskBacklogService.listForProject(projectId).stream()
                .filter(workItem -> workItem.getStatus() != WorkStatus.DONE)
                .sorted(Comparator.comparingInt(this::score).reversed().thenComparing(WorkItem::getDueDate))
                .toList();
    }
}
