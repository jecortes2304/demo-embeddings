package com.cortestudios.demoembeddings.exception;

import com.cortestudios.demoembeddings.model.generic.StandardErrorResponse;
import com.fasterxml.jackson.core.JsonParseException;
import jakarta.el.MethodNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<StandardErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        log.warn("Resource not found: {}", ex.getMessage());

        return buildErrorResponse(
            HttpStatus.NOT_FOUND,
            List.of(ex.getMessage())
        );
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<StandardErrorResponse> handleNotFound(HandlerMethodValidationException ex) {
        log.warn("Validation error: {}", ex.getMessage());

        return buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            List.of(ex.getMessage())
        );
    }

    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ResponseEntity<StandardErrorResponse> conflictResourceAlreadyExists(ResourceAlreadyExistsException ex) {
        log.warn("Resource already exists: {}", ex.getMessage());

        return buildErrorResponse(
            HttpStatus.CONFLICT,
            List.of(ex.getMessage())
        );
    }


    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<StandardErrorResponse> handleInvalidRequest(InvalidRequestException ex) {
        log.warn("Invalid request: {}", ex.getMessage());
        return buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            List.of(ex.getMessage())
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<StandardErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(err ->
                "Invalid value '" + err.getRejectedValue() +
                "' for field '" + err.getField() +
                "': " + err.getDefaultMessage()
            )
            .toList();

        return buildErrorResponse(HttpStatus.BAD_REQUEST, errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<StandardErrorResponse> handleMalformedJson(HttpMessageNotReadableException ex) {
        log.warn("Malformed JSON request: {}", ex.getMessage());
        List<String> errors = List.of("Malformed JSON request");
        return buildErrorResponse(HttpStatus.BAD_REQUEST, errors);
    }

    @ExceptionHandler(MethodNotFoundException.class)
    public ResponseEntity<StandardErrorResponse> handleResourceNotFound(MethodNotFoundException ex) {
        log.warn("Resource method not found: {}", ex.getMessage());
        List<String> errors = List.of(ex.getMessage() != null ? "Resource not found: " + ex.getMessage() : "Resource not found");
        return buildErrorResponse(HttpStatus.BAD_REQUEST, errors);
    }

    @ExceptionHandler(TypeMismatchException.class)
    public ResponseEntity<StandardErrorResponse> handleTypeMismatch(TypeMismatchException ex) {
        log.warn("Type mismatch: {}", ex.getMessage());
        List<String> errors = List.of("Type mismatch: " + ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, errors);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<StandardErrorResponse> handleGenericException(Exception ex) {
        log.error("An unexpected error occurred: {}", ex.getMessage(), ex);
        final List<String> errors = List.of("An unexpected error occurred: " + ex.getMessage());
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, errors);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<StandardErrorResponse> handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex) {
        log.warn("Method not supported: {}", ex.getMessage());
        List<String> errors = List.of("Method not supported: " + ex.getMessage());
        return buildErrorResponse(HttpStatus.METHOD_NOT_ALLOWED, errors);
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<StandardErrorResponse> handleGenericWebExchangeBindException(WebExchangeBindException ex) {
        log.error("Error in web exchange bind: {}", ex.getMessage(), ex);
        final List<String> errors = extractErrors(ex.getBindingResult());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, errors);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<StandardErrorResponse> handleBindException(BindException ex) {
        log.warn("Bind exception: {}", ex.getMessage());
        final List<String> errors = extractErrors(ex.getBindingResult());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, errors);
    }

    @ExceptionHandler(JsonParseException.class)
    public ResponseEntity<StandardErrorResponse> handleGenericJsonParseException(JsonParseException ex) {
        log.error("JSON parsing error: {}", ex.getMessage(), ex);
        List<String> errors = List.of("JSON parsing error: " + ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<StandardErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        log.warn("Constraint violation: {}", ex.getMessage());
        List<String> errors = new ArrayList<>();
        ex.getConstraintViolations().forEach(violation -> {
            String message = violation.getMessage();
            String propertyPath = violation.getPropertyPath().toString();
            String invalidValue = violation.getInvalidValue() != null ? violation.getInvalidValue().toString() : "";
            String errorMessage = String.format("Invalid value '%s' for property '%s': %s", invalidValue, propertyPath, message);
            errors.add(errorMessage);
        });
        return buildErrorResponse(HttpStatus.BAD_REQUEST, errors);
    }

    private List<String> extractErrors(BindingResult bindingResult) {
        List<String> errors = new ArrayList<>();
        bindingResult.getFieldErrors().forEach(objectError -> {
            String message = objectError.getDefaultMessage();
            String field = objectError.getField();
            String rejectedValue = objectError.getRejectedValue() != null ? objectError.getRejectedValue().toString() : "";
            String errorMessage = String.format("Invalid value '%s' for field '%s': %s", rejectedValue, field, message);
            errors.add(errorMessage);
        });
        return errors;
    }

    private ResponseEntity<StandardErrorResponse> buildErrorResponse(
            HttpStatus status,
            List<String> errors) {

        StandardErrorResponse response = StandardErrorResponse.builder()
            .statusCode(status.name())
            .statusMessage(status.getReasonPhrase())
            .errors(errors)
            .build();

        return ResponseEntity.status(status).body(response);
    }
}
