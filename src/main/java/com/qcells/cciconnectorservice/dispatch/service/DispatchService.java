package com.qcells.cciconnectorservice.dispatch.service;

import com.microsoft.azure.sdk.iot.service.DeliveryAcknowledgement;
import com.microsoft.azure.sdk.iot.service.IotHubServiceClientProtocol;
import com.microsoft.azure.sdk.iot.service.Message;
import com.microsoft.azure.sdk.iot.service.ServiceClient;
import com.qcells.cciconnectorservice.dispatch.dto.DispatchIotHubCtoDPayload;
import com.qcells.cciconnectorservice.dispatch.dto.DispatchReqDto;
import com.qcells.cciconnectorservice.dispatch.dto.DispatchResDto;
import com.qcells.cciconnectorservice.utils.exception.CciConnectorException;
import com.qcells.cciconnectorservice.utils.exception.ErrorTypeEnum;
import com.qcells.cciconnectorservice.utils.logger.AppLogger;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

import static com.qcells.cciconnectorservice.utils.ObjectMapperProvider.getObjectMapper;


@Service
@Log4j2
public class DispatchService {
    private final String iothubConnectionString;

    public DispatchService(@Value("${azure.iothub.connection-string}") String iothubConnectionString) {
        this.iothubConnectionString = iothubConnectionString;
    }

    public DispatchResDto sendDispatch(DispatchReqDto dispatchReqDto) {
        var methodName = "sendDispatch";

        validateRequest(dispatchReqDto);

        ServiceClient serviceClient = null;

        try {
            serviceClient = ServiceClient.createFromConnectionString(iothubConnectionString, IotHubServiceClientProtocol.AMQPS);
            serviceClient.open();

            String messageId = UUID.randomUUID().toString();

            DispatchIotHubCtoDPayload payload = DispatchIotHubCtoDPayload.builder()
                    .type("dispatch")
                    .messageId(messageId)
                    .deviceId(dispatchReqDto.getDeviceId())
                    .dispatchType(dispatchReqDto.getDispatchType())
                    .startDate(dispatchReqDto.getStartDate())
                    .endDate(dispatchReqDto.getEndDate())
                    .requestedAt(OffsetDateTime.now(ZoneOffset.UTC).withNano(0))
                    .build();

            String body = getObjectMapper().writeValueAsString(payload);

            Message message = new Message(body);
            message.setMessageId(messageId);
            message.setExpiryTimeUtc(Date.from(Instant.now().plus(1, ChronoUnit.HOURS)));
            message.setDeliveryAcknowledgement(DeliveryAcknowledgement.Full);

            serviceClient.send(dispatchReqDto.getDeviceId(), message);



            log.info(AppLogger.quickLog(methodName, "Dispatch message sent. deviceId: %s, messageId: %s, body: %s"
                    .formatted(dispatchReqDto.getDeviceId(), messageId, body)));

            return DispatchResDto.builder()
                    .deviceId(dispatchReqDto.getDeviceId())
                    .messageId(messageId)
                    .startDate(dispatchReqDto.getStartDate())
                    .endDate(dispatchReqDto.getEndDate())
                    .dispatchType(dispatchReqDto.getDispatchType())
                    .build();

        } catch (Exception e) {
            var message = "Failed to send dispatch message. deviceId: %s, due to: %s".formatted(dispatchReqDto.getDeviceId(), e.getMessage());
            log.error(AppLogger.quickLog(methodName, message), e);
            throw new CciConnectorException(ErrorTypeEnum.INTERNAL_ERROR, message, e);
        } finally {
            if (serviceClient != null) {
                try {
                    serviceClient.close();
                } catch (Exception e) {
                    log.error(AppLogger.quickLog(methodName, "Failed to close IoT Hub service client"), e);
                }
            }
        }
    }

    private void validateRequest(DispatchReqDto dispatchReqDto) {
        if (dispatchReqDto == null) {
            throw new CciConnectorException(ErrorTypeEnum.INVALID_INPUT, "dispatchReqDto must not be null");
        }
        if (dispatchReqDto.getDeviceId() == null || dispatchReqDto.getDeviceId().isBlank()) {
            throw new CciConnectorException(ErrorTypeEnum.INVALID_INPUT, "deviceId must not be blank");
        }
        if (dispatchReqDto.getStartDate() == null) {
            throw new CciConnectorException(ErrorTypeEnum.INVALID_INPUT, "startDate must not be null");
        }
        if (dispatchReqDto.getEndDate() == null) {
            throw new CciConnectorException(ErrorTypeEnum.INVALID_INPUT, "endDate must not be null");
        }
        if (dispatchReqDto.getDispatchType() == null) {
            throw new CciConnectorException(ErrorTypeEnum.INVALID_INPUT, "dispatchType must not be null");
        }
        if (dispatchReqDto.getEndDate().isBefore(dispatchReqDto.getStartDate())) {
            throw new CciConnectorException(ErrorTypeEnum.INVALID_INPUT, "endDate must be after startDate");
        }
    }

}
