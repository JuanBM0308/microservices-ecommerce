package com.ecommerce.order_service.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderLineItemsRequestDTO {

  @NotBlank(message = "The SKU is mandatory and cannot be blank")
  @Size(min = 3, max = 64, message = "The SKU must be between 3 and 64 characters")
  private String sku;

  @NotNull(message = "The price is mandatory and cannot be null")
  @DecimalMin(value = "0.01", inclusive = true, message = "The price must be greater than zero")
  @DecimalMax(
      value = "9999999999.99",
      inclusive = true,
      message = "The price exceeds the maximum allowed value")
  private BigDecimal price;

  @NotNull(message = "The quantity is mandatory")
  @Min(value = 1, message = "The quantity must be at least 1")
  @Max(value = 1_000_000_000, message = "The quantity exceeds the maximum allowed value")
  private Integer quantity;
}
