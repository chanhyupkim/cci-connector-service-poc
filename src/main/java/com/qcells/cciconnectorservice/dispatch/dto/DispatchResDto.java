package com.qcells.cciconnectorservice.dispatch.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Schema(description = "Dispatch API response dto")
public class DispatchResDto {
    private String deviceId;
    private OffsetDateTime startDate;
    private OffsetDateTime endDate;
    private DispatchTypeEnum dispatchType;
    private String messageId;
}
