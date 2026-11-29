package com.scholarsphere.common.error;

import feign.FeignException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Maps failures of downstream services to meaningful HTTP responses. */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
@ConditionalOnClass(name = "feign.FeignException")
public class FeignExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(FeignExceptionHandler.class);

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ApiError> handle(FeignException e, HttpServletRequest r) {
        HttpStatus status = switch (e.status()) {
            case 404 -> HttpStatus.NOT_FOUND;
            case 401 -> HttpStatus.UNAUTHORIZED;
            case 403 -> HttpStatus.FORBIDDEN;
            default -> HttpStatus.SERVICE_UNAVAILABLE;
        };
        log.warn("Downstream call failed: status={} msg={}", e.status(), e.getMessage());
        String msg = status == HttpStatus.SERVICE_UNAVAILABLE ? "Downstream service unavailable, try again later" : "Downstream: " + status.getReasonPhrase();
        return ResponseEntity.status(status).body(ApiError.of(status, msg, r.getRequestURI()));
    }
}
