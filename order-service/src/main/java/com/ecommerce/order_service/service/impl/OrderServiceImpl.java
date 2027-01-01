package com.ecommerce.order_service.service.impl;

import com.ecommerce.order_service.dto.OrderRequestDTO;
import com.ecommerce.order_service.dto.OrderResponseDTO;
import com.ecommerce.order_service.exepction.InsufficientStockException;
import com.ecommerce.order_service.exepction.ResourceNotFoundException;
import com.ecommerce.order_service.mapper.OrderMapper;
import com.ecommerce.order_service.model.Order;
import com.ecommerce.order_service.repository.OrderRepository;
import com.ecommerce.order_service.service.OrderService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

  private static final String INVENTORY_URI = "http://localhost:8082/api/v1/inventory/";

  private final OrderRepository orderRepository;
  private final OrderMapper orderMapper;
  private final WebClient.Builder webClientBuilder;

  @Override
  @Transactional
  public OrderResponseDTO create(OrderRequestDTO orderRequestDTO) {
    Order order = orderMapper.toOrder(orderRequestDTO);

    for (var item : order.getOrderLineItemsList()) {
      String sku = item.getSku();
      Integer quantity = item.getQuantity();

      Boolean inStock =
          webClientBuilder
              .build()
              .get()
              .uri(
                  INVENTORY_URI + sku,
                  uriBuilder -> uriBuilder.queryParam("quantity", quantity).build())
              .retrieve()
              .bodyToMono(Boolean.class)
              .block();

      if (!Boolean.TRUE.equals(inStock)) {
        throw new InsufficientStockException(sku);
      }
    }

    order.setOrderNumber(UUID.randomUUID().toString());
    Order savedOrder = orderRepository.save(order);

    log.info(
        "Order created - id={}, orderNumber={}", savedOrder.getId(), savedOrder.getOrderNumber());

    return orderMapper.toOrderResponseDTO(savedOrder);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<OrderResponseDTO> getAll(Pageable pageable) {
    Page<Order> orders = orderRepository.findAll(pageable);
    log.debug("Fetched {} orders", orders.getTotalElements());

    return orders.map(orderMapper::toOrderResponseDTO);
  }

  @Override
  @Transactional(readOnly = true)
  public OrderResponseDTO getById(Long id) {
    return orderMapper.toOrderResponseDTO(
        orderRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id)));
  }

  @Override
  @Transactional
  public void delete(Long id) {
    if (!orderRepository.existsById(id)) {
      throw new ResourceNotFoundException("Order", "id", id);
    }

    orderRepository.deleteById(id);

    log.warn("Order permanently deleted - id={}", id);
  }
}
