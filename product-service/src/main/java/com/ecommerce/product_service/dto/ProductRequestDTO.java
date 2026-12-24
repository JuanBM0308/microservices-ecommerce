package com.ecommerce.product_service.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductRequestDTO(

    @NotBlank(message = "The name of the product is required")
    @Size(min = 2, max = 120, message = "The name must be between 2 and 120 characters")
    String name,

    @Size(max = 1000, message = "The description cannot exceed 1000 characters")
    String description,

    @NotNull(message = "The price of the product is required")
    @PositiveOrZero(message = "The price of the product must be greater than or equal to zero")
    @DecimalMax(value = "999999999.99", message = "The price exceeds the maximum allowed value")
    @Digits(integer = 9, fraction = 2, message = "The price must have at most 9 integer digits and 2 decimal places")
    BigDecimal price)
{}
