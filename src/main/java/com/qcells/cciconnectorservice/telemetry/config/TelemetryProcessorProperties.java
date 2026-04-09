package com.qcells.cciconnectorservice.telemetry.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Setter
@Configuration
@ConfigurationProperties(prefix = "azure.iothub.eventhub")
@Getter
public class TelemetryProcessorProperties {
    private String connectionString;
    private String consumerGroup;
    private String eventhubName;
}