package com.ecommerce.inventory_service.exception;

import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
@Slf4j
public class GlobalControllerAdvice extends ResponseEntityExceptionHandler {

  private static final URI NOT_FOUND_TYPE = URI.create("https://ecommerce.com/jba/not-found");
  private static final URI DUPLICATE_TYPE =
      URI.create("https://ecommerce.com/jba/duplicate-resource");
  private static final URI VALIDATION_ERROR_TYPE =
      URI.create("https://ecommerce.com/jba/bad-request");
  private static final URI UNEXPECTED_ERROR_TYPE =
      URI.create("https://ecommerce.com/jba/unexpected-error");

  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<Object> handleResourceNotFoundException(
      ResourceNotFoundException ex, WebRequest request) {
    log.warn(
        "Resource not found - path={}, message={}", request.getDescription(false), ex.getMessage());

    ProblemDetail problemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    problemDetail.setTitle("Resource not found");
    problemDetail.setType(NOT_FOUND_TYPE);
    problemDetail.setProperty("resource", ex.getResourceName());
    problemDetail.setProperty("field", ex.getFieldName());
    problemDetail.setProperty("value", ex.getFieldValue());

    return handleExceptionInternal(
        ex, problemDetail, new HttpHeaders(), HttpStatus.NOT_FOUND, request);
  }

  @Override
  protected ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException ex,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    Map<String, String> errors = new LinkedHashMap<>();
    ex.getBindingResult()
        .getFieldErrors()
        .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
    ex.getBindingResult()
        .getGlobalErrors()
        .forEach(error -> errors.putIfAbsent(error.getObjectName(), error.getDefaultMessage()));

    return createValidationErrorResponse(ex, errors, headers, request);
  }

  @Override
  protected ResponseEntity<Object> handleHandlerMethodValidationException(
      HandlerMethodValidationException ex,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    Map<String, String> errors = new LinkedHashMap<>();
    ex.getParameterValidationResults()
        .forEach(result -> {
          String parameterName = result.getMethodParameter().getParameterName();
          String field = parameterName != null ? parameterName : "parameter";
          result
              .getResolvableErrors()
              .forEach(error -> errors.putIfAbsent(field, error.getDefaultMessage()));
        });

    return createValidationErrorResponse(ex, errors, headers, request);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<Object> handleUnexpectedException(Exception ex, WebRequest request) {
    log.error("Unexpected error - path={}", request.getDescription(false), ex);

    ProblemDetail problemDetail =
        ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "An unexpected error occurred; please contact the system administrator");
    problemDetail.setTitle("Unexpected error");
    problemDetail.setType(UNEXPECTED_ERROR_TYPE);

    return handleExceptionInternal(
        ex, problemDetail, new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);
  }

  @ExceptionHandler(DuplicateResourceException.class)
  public ResponseEntity<Object> handleDuplicateResourceException(
      DuplicateResourceException ex, WebRequest request) {
    log.warn(
        "Duplicate resource - path={}, message={}", request.getDescription(false), ex.getMessage());

    ProblemDetail problemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    problemDetail.setTitle("Duplicate resource");
    problemDetail.setType(DUPLICATE_TYPE);
    problemDetail.setProperty("resource", ex.getResourceName());
    problemDetail.setProperty("field", ex.getFieldName());
    problemDetail.setProperty("value", ex.getFieldValue());

    return handleExceptionInternal(
        ex, problemDetail, new HttpHeaders(), HttpStatus.CONFLICT, request);
  }

  @Override
  protected @Nullable ResponseEntity<Object> handleExceptionInternal(
      Exception ex,
      @Nullable Object body,
      HttpHeaders headers,
      HttpStatusCode statusCode,
      WebRequest request) {
    ResponseEntity<Object> response =
        super.handleExceptionInternal(ex, body, headers, statusCode, request);

    if (response != null && response.getBody() instanceof ProblemDetail problemDetail) {
      problemDetail.setProperty("timestamp", Instant.now().toString());
      if (request instanceof ServletWebRequest servletWebRequest) {
        problemDetail.setInstance(URI.create(servletWebRequest.getRequest().getRequestURI()));
      }
    }

    return response;
  }

  private ResponseEntity<Object> createValidationErrorResponse(
      Exception ex, Map<String, String> errors, HttpHeaders headers, WebRequest request) {
    log.warn(
        "Request validation failed - path={}, errors={}", request.getDescription(false), errors);

    ProblemDetail problemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Request validation failed");
    problemDetail.setTitle("Validation error");
    problemDetail.setType(VALIDATION_ERROR_TYPE);
    problemDetail.setProperty("errors", errors);

    return handleExceptionInternal(ex, problemDetail, headers, HttpStatus.BAD_REQUEST, request);
  }
}
