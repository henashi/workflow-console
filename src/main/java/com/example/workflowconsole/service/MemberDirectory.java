package com.example.workflowconsole.service;

import com.example.workflowconsole.domain.TeamMember;
import com.example.workflowconsole.store.WorkspaceStore;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class MemberDirectory {

    private final WorkspaceStore workspaceStore;
    private final ProjectRegistry projectRegistry;

    public MemberDirectory(WorkspaceStore workspaceStore, ProjectRegistry projectRegistry) {
        this.workspaceStore = workspaceStore;
        this.projectRegistry = projectRegistry;
    }

    public TeamMember registerMember(String name, String role, String specialty, int weeklyCapacityHours) {
        TeamMember member = new TeamMember(name, role, specialty, weeklyCapacityHours);
        return workspaceStore.saveMember(member);
    }

    public void assignToProject(String memberId, String projectId) {
        getMember(memberId);
        projectRegistry.attachMember(projectId, memberId);
    }

    public TeamMember getMember(String memberId) {
        return workspaceStore.findMember(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found: " + memberId));
    }

    public List<TeamMember> listMembersForProject(String projectId) {
        return projectRegistry.getProject(projectId).getMemberIds().stream()
                .map(this::getMember)
                .sorted(Comparator.comparing(TeamMember::getName))
                .toList();
    }
}
