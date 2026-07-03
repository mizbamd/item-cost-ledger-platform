package io.reference.cost.config;

import io.reference.cost.temporal.CostChangeActivitiesImpl;
import io.reference.cost.temporal.CostChangeWorkflowImpl;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowClientOptions;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.serviceclient.WorkflowServiceStubsOptions;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "cost.temporal.enabled", havingValue = "true")
public class TemporalWorkerConfig {

    @Bean
    WorkflowServiceStubs workflowServiceStubs(
            @Value("${cost.temporal.host:localhost}") String host,
            @Value("${cost.temporal.port:7233}") int port) {
        return WorkflowServiceStubs.newServiceStubs(
                WorkflowServiceStubsOptions.newBuilder()
                        .setTarget(host + ":" + port)
                        .build());
    }

    @Bean
    WorkflowClient workflowClient(WorkflowServiceStubs stubs) {
        return WorkflowClient.newInstance(stubs, WorkflowClientOptions.newBuilder().build());
    }

    @Bean
    WorkerFactory workerFactory(WorkflowClient client) {
        return WorkerFactory.newInstance(client);
    }

    @Bean
    ApplicationRunner temporalWorkerRunner(WorkerFactory workerFactory, CostChangeActivitiesImpl activities) {
        return args -> {
            Worker worker = workerFactory.newWorker("cost-change-task-queue");
            worker.registerWorkflowImplementationTypes(CostChangeWorkflowImpl.class);
            worker.registerActivitiesImplementations(activities);
            workerFactory.start();
        };
    }
}
