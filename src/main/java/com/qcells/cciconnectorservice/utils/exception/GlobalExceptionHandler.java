package com.qcells.cciconnectorservice.utils.exception;

import com.qcells.cciconnectorservice.utils.response.QResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CciConnectorException.class)
    public ResponseEntity<QResponse<Object>> handleCciConnectorException(
            HttpServletRequest request,
            CciConnectorException e) {

        HttpStatus status = switch (e.getErrorType()) {
            case INVALID_INPUT -> HttpStatus.BAD_REQUEST;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case EXTERNAL_API_ERROR -> HttpStatus.BAD_GATEWAY;
            case INTERNAL_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
        };

        var response = new QResponse<>(
                request.getRequestURI(),
                status,
                e.getMessage(),
                null
        );

        return new ResponseEntity<>(response, status);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<QResponse<Object>> handleException(
            HttpServletRequest request,
            Exception e) {

        var response = new QResponse<>(
                request.getRequestURI(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error.",
                null
        );
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}