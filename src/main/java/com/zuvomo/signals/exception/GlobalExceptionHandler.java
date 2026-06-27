package com.zuvomo.signals.exception;

import java.time.Clock;
import java.util.List;

import com.zuvomo.signals.dto.ApiErrorResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final Clock clock;

    public GlobalExceptionHandler(Clock clock) {
        this.clock = clock;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ApiErrorResponse handleMethodArgumentNotValid(MethodArgumentNotValidException exception) {
        List<String> details = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
        return error(HttpStatus.BAD_REQUEST, "Validation failed", details);
    }

    @ExceptionHandler({
            BusinessValidationException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ApiErrorResponse handleBadRequest(Exception exception) {
        return error(HttpStatus.BAD_REQUEST, "Bad request", List.of(exception.getMessage()));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    ApiErrorResponse handleNotFound(ResourceNotFoundException exception) {
        return error(HttpStatus.NOT_FOUND, "Not found", List.of(exception.getMessage()));
    }

    @ExceptionHandler(ExternalPriceException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    ApiErrorResponse handleExternalPrice(ExternalPriceException exception) {
        return error(HttpStatus.BAD_GATEWAY, "External price service unavailable", List.of(exception.getMessage()));
    }

    private ApiErrorResponse error(HttpStatus status, String error, List<String> details) {
        return new ApiErrorResponse(clock.instant(), status.value(), error, details);
    }
}
