package com.example.workflowconsole.domain;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

public class Project {

    private final String id;
    private final String name;
    private final String objective;
    private final LocalDate kickOffDate;
    private final Set<String> memberIds = new LinkedHashSet<>();
    private final Set<String> workItemIds = new LinkedHashSet<>();

    public Project(String name, String objective, LocalDate kickOffDate) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.objective = objective;
        this.kickOffDate = kickOffDate;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getObjective() {
        return objective;
    }

    public LocalDate getKickOffDate() {
        return kickOffDate;
    }

    public Set<String> getMemberIds() {
        return memberIds;
    }

    public Set<String> getWorkItemIds() {
        return workItemIds;
    }
}
