package com.example.workflowconsole.domain;

import java.util.UUID;

public class TeamMember {

    private final String id;
    private final String name;
    private final String role;
    private final String specialty;
    private final int weeklyCapacityHours;

    public TeamMember(String name, String role, String specialty, int weeklyCapacityHours) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.role = role;
        this.specialty = specialty;
        this.weeklyCapacityHours = weeklyCapacityHours;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    public String getSpecialty() {
        return specialty;
    }

    public int getWeeklyCapacityHours() {
        return weeklyCapacityHours;
    }
}
