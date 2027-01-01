package com.ecommerce.order_service.dto;

import java.util.List;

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
public class OrderResponseDTO {

  private Long id;
  private String orderNumber;
  private List<OrderLineItemsResponseDTO> orderLineItemsResponseDtoList;
}
