package com.example.bankcards;

import com.example.bankcards.dto.ErrorResponseDto;
import com.example.bankcards.exception.ObjectNotFoundException;
import com.example.bankcards.exception.UnsupportedTransferException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Base exception handler.
 */
@Slf4j
@ControllerAdvice(basePackages = "com.example.bankcards")
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Void> on(AuthenticationException exception, WebRequest request) {
        log.warn("Authentication error: {}", exception.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Void> on(AccessDeniedException exception, WebRequest request) {
        log.warn("Access denied: {}", exception.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @ExceptionHandler(ObjectNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> on(ObjectNotFoundException exception, WebRequest request) {
        log.error("Unexpected error while processing request", exception);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponseDto(404, exception.getMessage(), ""));
    }

    @ExceptionHandler(UnsupportedTransferException.class)
    public ResponseEntity<ErrorResponseDto> on(UnsupportedTransferException exception, WebRequest request) {
        log.error("Unexpected error while processing request", exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponseDto(500, exception.getMessage(), ""));
    }

    @ExceptionHandler(Throwable.class)
    public ResponseEntity<ErrorResponseDto> on(Throwable exception, WebRequest request) {
        log.error("Unexpected error while processing request", exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponseDto(500, "Unexpected error, please contact the administrator", ""));
    }

}
