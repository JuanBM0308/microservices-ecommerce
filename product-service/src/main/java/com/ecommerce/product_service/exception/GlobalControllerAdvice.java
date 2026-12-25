package com.ecommerce.product_service.exception;

import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

@RestControllerAdvice
@Slf4j
public class GlobalControllerAdvice {

  @ExceptionHandler(ResourceNotFoundException.class)
  public ProblemDetail handleResourceNotFoundException(
      ResourceNotFoundException ex, WebRequest request) {
    log.warn(
        "Resource not found - Path: {}, Message: {}",
        request.getDescription(false),
        ex.getMessage());

    ProblemDetail problemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());

    problemDetail.setTitle("Resource not found");
    problemDetail.setType(URI.create("https://ecommerce.com/jba/not-found"));

    problemDetail.setProperty("timestamp", Instant.now().toString());
    problemDetail.setProperty("resource", ex.getResourceName());
    problemDetail.setProperty("field", ex.getFieldName());
    problemDetail.setProperty("value", ex.getFieldValue());

    return problemDetail;
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ProblemDetail handleMethodArgumentNotValidException(
      MethodArgumentNotValidException ex, WebRequest request) {
    ProblemDetail problemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Field validation has failed");

    problemDetail.setTitle("Field validation error");
    problemDetail.setType(URI.create("https://ecommerce.com/jba/bad-request"));
    problemDetail.setProperty("timestamp", Instant.now().toString());

    Map<String, String> errorMap = new HashMap<>();
    ex.getBindingResult()
        .getFieldErrors()
        .forEach(error -> errorMap.put(error.getField(), error.getDefaultMessage()));

    problemDetail.setProperty("errors", errorMap);

    return problemDetail;
  }

  @ExceptionHandler(Exception.class)
  public ProblemDetail dandleException(Exception ex, WebRequest request) {
    log.error("Unexpected error {}: {}", request.getDescription(false), ex.getMessage(), ex);

    ProblemDetail problemDetail =
        ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "An unexpected error has occurred; please contact the system administrator");

    problemDetail.setTitle("Unexpected error");
    problemDetail.setType(URI.create("https://ecommerce.com/jba/unexpected-error"));
    problemDetail.setProperty("timestamp", Instant.now().toString());

    return problemDetail;
  }
}
