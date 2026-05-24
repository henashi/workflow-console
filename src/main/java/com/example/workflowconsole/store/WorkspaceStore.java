package com.example.workflowconsole.store;

import com.example.workflowconsole.domain.FocusSession;
import com.example.workflowconsole.domain.Project;
import com.example.workflowconsole.domain.TeamMember;
import com.example.workflowconsole.domain.WorkItem;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WorkspaceStore {

    private final Map<String, Project> projects = new ConcurrentHashMap<>();
    private final Map<String, TeamMember> members = new ConcurrentHashMap<>();
    private final Map<String, WorkItem> workItems = new ConcurrentHashMap<>();
    private final Map<String, FocusSession> focusSessions = new ConcurrentHashMap<>();

    public Project saveProject(Project project) {
        projects.put(project.getId(), project);
        return project;
    }

    public TeamMember saveMember(TeamMember member) {
        members.put(member.getId(), member);
        return member;
    }

    public WorkItem saveWorkItem(WorkItem workItem) {
        workItems.put(workItem.getId(), workItem);
        return workItem;
    }

    public FocusSession saveFocusSession(FocusSession session) {
        focusSessions.put(session.getId(), session);
        return session;
    }

    public Optional<Project> findProject(String projectId) {
        return Optional.ofNullable(projects.get(projectId));
    }

    public Optional<TeamMember> findMember(String memberId) {
        return Optional.ofNullable(members.get(memberId));
    }

    public Optional<WorkItem> findWorkItem(String workItemId) {
        return Optional.ofNullable(workItems.get(workItemId));
    }

    public Optional<FocusSession> findFocusSession(String sessionId) {
        return Optional.ofNullable(focusSessions.get(sessionId));
    }

    public Collection<Project> allProjects() {
        return projects.values();
    }

    public Collection<TeamMember> allMembers() {
        return members.values();
    }

    public Collection<WorkItem> allWorkItems() {
        return workItems.values();
    }

    public Collection<FocusSession> allFocusSessions() {
        return focusSessions.values();
    }

    public boolean isEmpty() {
        return projects.isEmpty() && members.isEmpty() && workItems.isEmpty();
    }
}
