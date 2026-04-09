package com.qcells.cciconnectorservice.telemetry.service;

import com.qcells.cciconnectorservice.utils.logger.AppLogger;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

@Log4j2
@Component
@RequiredArgsConstructor
public class TelemetryEventHandler {

    public void handle(String body, String partitionId, long sequenceNumber) {
        var methodName = "handle";

        try {
            log.info(AppLogger.quickLog(methodName,
                    "Telemetry received. partitionId: %s, sequenceNumber: %s, body: %s"
                            .formatted(partitionId, sequenceNumber, body)));

        } catch (Exception e) {
            log.error(AppLogger.quickLog(methodName,
                    "Failed to handle telemetry. partitionId: %s, sequenceNumber: %s"
                            .formatted(partitionId, sequenceNumber)), e);
            throw e;
        }
    }
}