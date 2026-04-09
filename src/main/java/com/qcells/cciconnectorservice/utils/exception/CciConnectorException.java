package com.qcells.cciconnectorservice.utils.exception;

import lombok.Getter;

@Getter
public class CciConnectorException extends RuntimeException {
    private final ErrorTypeEnum errorType;

    public CciConnectorException(ErrorTypeEnum errorType, String message) {
        super(message);
        this.errorType = errorType;
    }

    public CciConnectorException(ErrorTypeEnum errorType, String message, Throwable cause) {
        super(message, cause);
        this.errorType = errorType;
    }
}
