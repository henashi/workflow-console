package com.example.workflowconsole.bootstrap;

import com.example.workflowconsole.domain.FocusSession;
import com.example.workflowconsole.domain.Project;
import com.example.workflowconsole.domain.TeamMember;
import com.example.workflowconsole.domain.WorkItem;
import com.example.workflowconsole.domain.WorkType;
import com.example.workflowconsole.service.DependencyPlanner;
import com.example.workflowconsole.service.FocusSessionManager;
import com.example.workflowconsole.service.MemberDirectory;
import com.example.workflowconsole.service.ProjectRegistry;
import com.example.workflowconsole.service.TaskBacklogService;
import com.example.workflowconsole.store.WorkspaceStore;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class SampleDataLoader {

    private final WorkspaceStore workspaceStore;
    private final ProjectRegistry projectRegistry;
    private final MemberDirectory memberDirectory;
    private final TaskBacklogService taskBacklogService;
    private final DependencyPlanner dependencyPlanner;
    private final FocusSessionManager focusSessionManager;

    public SampleDataLoader(WorkspaceStore workspaceStore,
                            ProjectRegistry projectRegistry,
                            MemberDirectory memberDirectory,
                            TaskBacklogService taskBacklogService,
                            DependencyPlanner dependencyPlanner,
                            FocusSessionManager focusSessionManager) {
        this.workspaceStore = workspaceStore;
        this.projectRegistry = projectRegistry;
        this.memberDirectory = memberDirectory;
        this.taskBacklogService = taskBacklogService;
        this.dependencyPlanner = dependencyPlanner;
        this.focusSessionManager = focusSessionManager;
    }

    public String loadIfNeeded() {
        if (!workspaceStore.isEmpty()) {
            return projectRegistry.listProjects().get(0).getId();
        }

        Project project = projectRegistry.createProject(
                "Automation Delivery Console",
                "Build a non-web operating console for workflow planning and execution",
                LocalDate.now().minusDays(5)
        );

        TeamMember architect = memberDirectory.registerMember("Lin", "Architect", "automation design", 30);
        TeamMember engineer = memberDirectory.registerMember("Qiao", "Engineer", "delivery tooling", 28);
        TeamMember analyst = memberDirectory.registerMember("Ming", "Analyst", "quality reporting", 24);

        memberDirectory.assignToProject(architect.getId(), project.getId());
        memberDirectory.assignToProject(engineer.getId(), project.getId());
        memberDirectory.assignToProject(analyst.getId(), project.getId());

        WorkItem discovery = taskBacklogService.createWorkItem(
                project.getId(),
                "Clarify operating workflow and domain boundaries",
                WorkType.PLANNING,
                architect.getId(),
                4,
                LocalDate.now().plusDays(1)
        );
        WorkItem commandModel = taskBacklogService.createWorkItem(
                project.getId(),
                "Design execution command model",
                WorkType.DEVELOPMENT,
                architect.getId(),
                6,
                LocalDate.now().plusDays(2)
        );
        WorkItem analytics = taskBacklogService.createWorkItem(
                project.getId(),
                "Implement progress analytics module",
                WorkType.AUTOMATION,
                engineer.getId(),
                8,
                LocalDate.now().plusDays(3)
        );
        WorkItem snapshot = taskBacklogService.createWorkItem(
                project.getId(),
                "Export runtime snapshot for operators",
                WorkType.DOCUMENTATION,
                analyst.getId(),
                5,
                LocalDate.now().plusDays(4)
        );
        WorkItem rehearsal = taskBacklogService.createWorkItem(
                project.getId(),
                "Run quality rehearsal and acceptance checks",
                WorkType.TESTING,
                analyst.getId(),
                4,
                LocalDate.now().plusDays(5)
        );
        WorkItem packaging = taskBacklogService.createWorkItem(
                project.getId(),
                "Package console for container execution",
                WorkType.AUTOMATION,
                engineer.getId(),
                6,
                LocalDate.now().plusDays(2)
        );

        dependencyPlanner.linkDependency(commandModel.getId(), discovery.getId());
        dependencyPlanner.linkDependency(analytics.getId(), commandModel.getId());
        dependencyPlanner.linkDependency(snapshot.getId(), analytics.getId());
        dependencyPlanner.linkDependency(rehearsal.getId(), snapshot.getId());
        dependencyPlanner.linkDependency(packaging.getId(), analytics.getId());

        dependencyPlanner.refreshBlockerState(commandModel.getId());
        dependencyPlanner.refreshBlockerState(analytics.getId());
        dependencyPlanner.refreshBlockerState(snapshot.getId());
        dependencyPlanner.refreshBlockerState(rehearsal.getId());
        dependencyPlanner.refreshBlockerState(packaging.getId());

        FocusSession discoverySession = focusSessionManager.startSession(discovery.getId(), architect.getId(), 120);
        focusSessionManager.completeSession(discoverySession.getId(), 240);
        dependencyPlanner.refreshBlockerState(commandModel.getId());

        FocusSession designSession = focusSessionManager.startSession(commandModel.getId(), architect.getId(), 180);
        focusSessionManager.completeSession(designSession.getId(), 360);
        dependencyPlanner.refreshBlockerState(analytics.getId());

        FocusSession analyticsSession = focusSessionManager.startSession(analytics.getId(), engineer.getId(), 180);
        focusSessionManager.completeSession(analyticsSession.getId(), 180);
        dependencyPlanner.refreshBlockerState(snapshot.getId());
        dependencyPlanner.refreshBlockerState(packaging.getId());

        return project.getId();
    }
}
