package com.matigfv.bff.shared.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.concurrent.ExecutionException;

@RestControllerAdvice
@Slf4j
public class ErrorHandler {

    @ExceptionHandler(BackendUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleBackendUnavailableException(BackendUnavailableException ex) {
        log.warn("BFF: a backend the page needs is down: {}", ex.getMessage());

        var errorResponse = ErrorResponse.builder()
                .statusCode(String.valueOf(HttpStatus.BAD_GATEWAY.value()))
                .title("Backend Unavailable")
                .detail(ex.getMessage())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(errorResponse);
    }

    @ExceptionHandler(ExecutionException.class)
    public ResponseEntity<ErrorResponse> handleExecutionException(ExecutionException ex) {
        if (ex.getCause() instanceof BackendUnavailableException backendDown) {
            return handleBackendUnavailableException(backendDown);
        }

        log.error("Unexpected error while building the page", ex);

        var errorResponse = ErrorResponse.builder()
                .statusCode(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()))
                .title("Unexpected Error")
                .detail("Check logs for more details")
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(errorResponse);
    }
}
