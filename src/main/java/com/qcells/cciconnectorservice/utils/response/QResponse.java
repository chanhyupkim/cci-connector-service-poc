package com.qcells.cciconnectorservice.utils.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Getter
@Schema(description = "Common Response Format")
@NoArgsConstructor
public class QResponse<T> {
    @Schema(name="timestamp", description = "Response timestamp.", example="2024-03-12 02:33:57")
    private String timestamp;
    @Schema(name="statusCode", description = "API status code.", example="200")
    private int statusCode;
    @Schema(name="status", description = "API status message.", example="OK")
    private HttpStatus status;
    @Schema(name="path", description = "API path.", example="/dispatch")
    private String path;
    @Schema(name="message", description = "API message(include error message)", example="Success.")
    private String message;
    private T data;



    public QResponse(final String requestUri, final HttpStatus httpStatus, final String message, final T data) {
        OffsetDateTime nowOffsetTime = OffsetDateTime.now(ZoneOffset.UTC);
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");

        this.timestamp = dateFmt.format(nowOffsetTime);
        this.statusCode = httpStatus.value();
        this.path = requestUri;
        this.status = httpStatus; // OK, Created, Bad Request ...
        this.message = message; // Success. / deviceId must not be blank
        this.data = data;
    }
}
