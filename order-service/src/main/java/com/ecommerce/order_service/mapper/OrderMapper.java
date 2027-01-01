package com.ecommerce.order_service.mapper;

import com.ecommerce.order_service.dto.OrderLineItemsRequestDTO;
import com.ecommerce.order_service.dto.OrderLineItemsResponseDTO;
import com.ecommerce.order_service.dto.OrderRequestDTO;
import com.ecommerce.order_service.dto.OrderResponseDTO;
import com.ecommerce.order_service.model.Order;
import com.ecommerce.order_service.model.OrderLineItems;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface OrderMapper {

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "orderNumber", ignore = true)
  @Mapping(target = "orderLineItemsList", source = "orderLineItemsRequestDtoList")
  Order toOrder(OrderRequestDTO orderRequestDTO);

  @Mapping(target = "id", ignore = true)
  OrderLineItems toOrderLineItems(OrderLineItemsRequestDTO orderLineItemsRequestDTO);

  @Mapping(target = "orderLineItemsResponseDtoList", source = "orderLineItemsList")
  OrderResponseDTO toOrderResponseDTO(Order order);

  OrderLineItemsResponseDTO toOrderLineItemsResponseDTO(OrderLineItems orderLineItems);
}
