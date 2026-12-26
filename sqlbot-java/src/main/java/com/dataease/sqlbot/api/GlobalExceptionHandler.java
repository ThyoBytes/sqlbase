package com.dataease.sqlbot.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;

/** 统一处理普通 HTTP 请求错误；模型流中的错误仍使用 SSE error 事件。 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleStatus(ResponseStatusException error, ServerWebExchange exchange) {
        HttpStatus status = HttpStatus.valueOf(error.getStatusCode().value());
        String code = status == HttpStatus.UNAUTHORIZED ? "UNAUTHORIZED"
                : status == HttpStatus.FORBIDDEN ? "FORBIDDEN"
                : status == HttpStatus.BAD_REQUEST ? "BAD_REQUEST" : "REQUEST_ERROR";
        String message = status == HttpStatus.UNAUTHORIZED ? "authentication required"
                : status == HttpStatus.FORBIDDEN ? "access denied"
                : status == HttpStatus.BAD_REQUEST ? "request is invalid" : "request failed";
        return response(exchange, status, code, message);
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ApiError> handleValidation(WebExchangeBindException error, ServerWebExchange exchange) {
        return response(exchange, HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "request validation failed");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleArgument(IllegalArgumentException error, ServerWebExchange exchange) {
        return response(exchange, HttpStatus.BAD_REQUEST, "INVALID_ARGUMENT", "request contains invalid values");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception error, ServerWebExchange exchange) {
        log.error("未处理请求异常 requestId={} errorType={}", requestId(exchange),
                error.getClass().getSimpleName());
        return response(exchange, HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "internal server error");
    }

    private ResponseEntity<ApiError> response(ServerWebExchange exchange, HttpStatus status,
                                              String code, String message) {
        return ResponseEntity.status(status).body(new ApiError(requestId(exchange), code, message, Instant.now()));
    }

    private String requestId(ServerWebExchange exchange) {
        String requestId = exchange.getRequest().getHeaders().getFirst("X-Request-ID");
        return requestId == null || requestId.isBlank() ? "unknown" : requestId;
    }
}
