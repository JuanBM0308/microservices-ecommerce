package com.ecommerce.order_service.exepction;

import lombok.Getter;

@Getter
public class InsufficientStockException extends RuntimeException {

  private final String sku;

  public InsufficientStockException(String sku) {
    super("There is not enough stock for product: " + sku);
    this.sku = sku;
  }
}
