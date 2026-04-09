package com.qcells.cciconnectorservice.dispatch.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DispatchIotHubCtoDPayload {
    private String type = "dispatch";
    private String messageId;
    private String deviceId;
    private DispatchTypeEnum dispatchType;
    private OffsetDateTime startDate;
    private OffsetDateTime endDate;
    private OffsetDateTime requestedAt;
}
