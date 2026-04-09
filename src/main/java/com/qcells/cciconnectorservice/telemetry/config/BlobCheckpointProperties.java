package com.qcells.cciconnectorservice.telemetry.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "azure.storage.blob")
public class BlobCheckpointProperties {
    private String connectionString;
    private String containerName;
}