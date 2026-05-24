package com.example.workflowconsole.runner;

import com.example.workflowconsole.bootstrap.SampleDataLoader;
import com.example.workflowconsole.service.OperationsDigestService;
import com.example.workflowconsole.service.SnapshotExporter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DemoScenarioRunner implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(DemoScenarioRunner.class);

    private final SampleDataLoader sampleDataLoader;
    private final OperationsDigestService operationsDigestService;
    private final SnapshotExporter snapshotExporter;

    public DemoScenarioRunner(SampleDataLoader sampleDataLoader,
                              OperationsDigestService operationsDigestService,
                              SnapshotExporter snapshotExporter) {
        this.sampleDataLoader = sampleDataLoader;
        this.operationsDigestService = operationsDigestService;
        this.snapshotExporter = snapshotExporter;
    }

    @Override
    public void run(ApplicationArguments args) {
        String projectId = sampleDataLoader.loadIfNeeded();
        String digest = operationsDigestService.composeDigest(projectId);
        logger.info(System.lineSeparator() + digest);
        logger.info("Snapshot exported to {}", snapshotExporter.exportProjectSnapshot(projectId).toAbsolutePath());
        logger.info("Application ready");
    }
}
