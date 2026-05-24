package com.example.workflowconsole.service;

import com.example.workflowconsole.domain.TeamMember;
import com.example.workflowconsole.domain.WorkItem;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OperationsDigestService {

    private final ProjectRegistry projectRegistry;
    private final MemberDirectory memberDirectory;
    private final TaskBacklogService taskBacklogService;
    private final PriorityEngine priorityEngine;
    private final SprintPlanner sprintPlanner;
    private final ProgressAnalyticsService progressAnalyticsService;

    public OperationsDigestService(ProjectRegistry projectRegistry,
                                   MemberDirectory memberDirectory,
                                   TaskBacklogService taskBacklogService,
                                   PriorityEngine priorityEngine,
                                   SprintPlanner sprintPlanner,
                                   ProgressAnalyticsService progressAnalyticsService) {
        this.projectRegistry = projectRegistry;
        this.memberDirectory = memberDirectory;
        this.taskBacklogService = taskBacklogService;
        this.priorityEngine = priorityEngine;
        this.sprintPlanner = sprintPlanner;
        this.progressAnalyticsService = progressAnalyticsService;
    }

    public String composeDigest(String projectId) {
        ProgressAnalyticsService.ProjectHealthSnapshot snapshot = progressAnalyticsService.buildSnapshot(projectId);
        List<TeamMember> members = memberDirectory.listMembersForProject(projectId);
        List<WorkItem> topItems = priorityEngine.rankProjectBacklog(projectId).stream().limit(3).toList();
        int planningCapacity = members.stream().mapToInt(TeamMember::getWeeklyCapacityHours).sum() / 5;
        List<WorkItem> dailyPlan = sprintPlanner.buildDailyPlan(projectId, Math.max(6, planningCapacity));

        String memberLine = members.stream()
                .map(member -> member.getName() + "(" + member.getSpecialty() + ")")
                .collect(Collectors.joining(", "));

        String topItemLine = topItems.stream()
                .map(item -> item.getTitle() + "=" + priorityEngine.score(item))
                .collect(Collectors.joining(" | "));

        String planLine = dailyPlan.stream()
                .map(WorkItem::getTitle)
                .collect(Collectors.joining(" -> "));

        return new StringBuilder()
                .append("Workflow Digest").append(System.lineSeparator())
                .append("Project: ").append(snapshot.projectName()).append(System.lineSeparator())
                .append("Members: ").append(memberLine).append(System.lineSeparator())
                .append("Items: ").append(snapshot.totalItems())
                .append(", done=").append(snapshot.doneCount())
                .append(", inProgress=").append(snapshot.inProgressCount())
                .append(", ready=").append(snapshot.readyCount())
                .append(", blocked=").append(snapshot.blockedCount())
                .append(System.lineSeparator())
                .append("Completion: ").append(String.format("%.1f%%", snapshot.completionRate())).append(System.lineSeparator())
                .append("Hours: estimated=").append(snapshot.totalEstimatedHours())
                .append(", actual=").append(snapshot.totalActualHours())
                .append(System.lineSeparator())
                .append("Risks: dueSoon=").append(snapshot.dueSoonCount())
                .append(", dependencies=").append(snapshot.dependencyRiskCount())
                .append(System.lineSeparator())
                .append("Top priorities: ").append(topItemLine).append(System.lineSeparator())
                .append("Today plan: ").append(planLine.isBlank() ? "No eligible work items" : planLine).append(System.lineSeparator())
                .append("Backlog size: ").append(taskBacklogService.listForProject(projectId).size())
                .toString();
    }
}
