package com.qcells.cciconnectorservice.telemetry.service;

import com.azure.messaging.eventhubs.EventProcessorClient;
import com.azure.messaging.eventhubs.EventProcessorClientBuilder;
import com.azure.messaging.eventhubs.checkpointstore.blob.BlobCheckpointStore;
import com.azure.messaging.eventhubs.models.ErrorContext;
import com.azure.messaging.eventhubs.models.EventContext;
import com.azure.messaging.eventhubs.models.EventPosition;
import com.azure.storage.blob.BlobContainerAsyncClient;
import com.azure.storage.blob.BlobContainerClientBuilder;
import com.qcells.cciconnectorservice.telemetry.config.BlobCheckpointProperties;
import com.qcells.cciconnectorservice.telemetry.config.TelemetryProcessorProperties;
import com.qcells.cciconnectorservice.utils.logger.AppLogger;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

@Log4j2
@Service
@RequiredArgsConstructor
public class TelemetryService {

    private final TelemetryProcessorProperties telemetryProcessorProperties;
    private final BlobCheckpointProperties blobCheckpointProperties;
    private final TelemetryEventHandler telemetryEventHandler;

    private EventProcessorClient eventProcessorClient;

    @PostConstruct
    public void start() {
        var methodName = "start";
        BlobContainerAsyncClient blobContainerAsyncClient =
                new BlobContainerClientBuilder()
                        .connectionString(blobCheckpointProperties.getConnectionString())
                        .containerName(blobCheckpointProperties.getContainerName())
                        .buildAsyncClient();

        blobContainerAsyncClient.createIfNotExists().block();

        BlobCheckpointStore checkpointStore = new BlobCheckpointStore(blobContainerAsyncClient);

        this.eventProcessorClient = new EventProcessorClientBuilder()
                .connectionString(
                        telemetryProcessorProperties.getConnectionString(),
                        telemetryProcessorProperties.getEventhubName()
                )
                .consumerGroup(telemetryProcessorProperties.getConsumerGroup())
                .checkpointStore(checkpointStore)
                .initialPartitionEventPosition(partitionId -> EventPosition.latest())
                .processEvent(this::processEvent)
                .processError(this::processError)
                .buildEventProcessorClient();

        this.eventProcessorClient.start();
        log.info(AppLogger.quickLog(methodName,"Telemetry EventProcessorClient started."));
    }

    @PreDestroy
    public void stop() {
        var methodName = "stop";
        if (this.eventProcessorClient != null) {
            this.eventProcessorClient.stop();
            log.info(AppLogger.quickLog(methodName,"Telemetry EventProcessorClient stopped."));
        }
    }

    private void processEvent(EventContext context) {
        var methodName = "processEvent";
        if (context.getEventData() == null) {
            return;
        }

        var event = context.getEventData();
        var partitionId = context.getPartitionContext().getPartitionId();
        var body = event.getBodyAsString();

        telemetryEventHandler.handle(body, partitionId, event.getSequenceNumber());

        context.updateCheckpoint();
    }

    private void processError(ErrorContext context) {
        var methodName = "processError";
        var partitionId = context.getPartitionContext() != null
                ? context.getPartitionContext().getPartitionId()
                : "unknown";

        log.error(AppLogger.quickLog(methodName,
                        "Telemetry processor error. partitionId: %s, error: %s"
                                .formatted(partitionId, context.getThrowable().getMessage())),
                context.getThrowable());
    }
}