package com.ecommerce.inventory_service.exception;

import java.io.Serial;
import lombok.Getter;

@Getter
public class DuplicateResourceException extends RuntimeException {

  @Serial private static final long serialVersionUID = 1L;

  private final String resourceName;
  private final String fieldName;
  private final Object fieldValue;

  public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
    super(String.format("Duplicate %s with '%s': '%s'", resourceName, fieldName, fieldValue));
    this.resourceName = resourceName;
    this.fieldName = fieldName;
    this.fieldValue = fieldValue;
  }
}
