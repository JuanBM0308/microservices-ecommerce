package com.ecommerce.inventory_service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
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
public class InventoryRequestDTO {

  @NotBlank(message = "The SKU is mandatory and cannot be blank")
  @Size(min = 3, max = 64, message = "The SKU must be between 3 and 64 characters")
  @Pattern(
      regexp = "^[A-Za-z0-9._-]+$",
      message = "The SKU can only contain letters, numbers, dots, underscores, and hyphens")
  private String sku;

  @NotNull(message = "The quantity is mandatory")
  @Min(value = 0, message = "The quantity cannot be negative")
  @Max(value = 1_000_000_000, message = "The quantity exceeds the maximum allowed value")
  private Integer quantity;
}
