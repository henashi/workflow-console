package com.example.workflowconsole.schedule;

import com.example.workflowconsole.service.ProgressAnalyticsService;
import com.example.workflowconsole.service.ProjectRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class HeartbeatReporter {

    private static final Logger logger = LoggerFactory.getLogger(HeartbeatReporter.class);

    private final ProjectRegistry projectRegistry;
    private final ProgressAnalyticsService progressAnalyticsService;

    public HeartbeatReporter(ProjectRegistry projectRegistry, ProgressAnalyticsService progressAnalyticsService) {
        this.projectRegistry = projectRegistry;
        this.progressAnalyticsService = progressAnalyticsService;
    }

    @Scheduled(initialDelay = 60000, fixedDelay = 60000)
    public void report() {
        projectRegistry.listProjects().stream().findFirst().ifPresent(project -> {
            ProgressAnalyticsService.ProjectHealthSnapshot snapshot = progressAnalyticsService.buildSnapshot(project.getId());
            logger.info(
                    "Heartbeat: project={}, totalItems={}, completion={}%, blocked={}, dueSoon={}",
                    snapshot.projectName(),
                    snapshot.totalItems(),
                    String.format("%.1f", snapshot.completionRate()),
                    snapshot.blockedCount(),
                    snapshot.dueSoonCount()
            );
        });
    }
}
