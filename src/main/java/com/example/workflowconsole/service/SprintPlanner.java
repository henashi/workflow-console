package com.example.workflowconsole.service;

import com.example.workflowconsole.domain.WorkItem;
import com.example.workflowconsole.domain.WorkStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SprintPlanner {

    private final PriorityEngine priorityEngine;
    private final DependencyPlanner dependencyPlanner;

    public SprintPlanner(PriorityEngine priorityEngine, DependencyPlanner dependencyPlanner) {
        this.priorityEngine = priorityEngine;
        this.dependencyPlanner = dependencyPlanner;
    }

    public List<WorkItem> buildDailyPlan(String projectId, int capacityHours) {
        List<WorkItem> plan = new ArrayList<>();
        int remainingCapacity = capacityHours;
        for (WorkItem workItem : priorityEngine.rankProjectBacklog(projectId)) {
            if (workItem.getStatus() == WorkStatus.BLOCKED || !dependencyPlanner.dependenciesResolved(workItem)) {
                continue;
            }
            if (workItem.getEstimatedHours() <= remainingCapacity || plan.isEmpty()) {
                plan.add(workItem);
                remainingCapacity -= Math.min(workItem.getEstimatedHours(), remainingCapacity);
            }
            if (remainingCapacity <= 0) {
                break;
            }
        }
        return plan;
    }
}
