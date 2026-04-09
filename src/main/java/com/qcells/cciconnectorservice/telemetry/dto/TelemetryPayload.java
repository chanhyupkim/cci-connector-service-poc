package com.qcells.cciconnectorservice.telemetry.dto;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.Map;

@Data
public class TelemetryPayload {
    private String deviceId;
    private OffsetDateTime timestamp;
    private Map<String, Object> metrics;
}