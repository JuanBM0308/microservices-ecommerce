package com.ecommerce.order_service.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrderLineItemsResponseDTO {

  private Long id;
  private String sku;
  private BigDecimal price;
  private Integer quantity;
}
