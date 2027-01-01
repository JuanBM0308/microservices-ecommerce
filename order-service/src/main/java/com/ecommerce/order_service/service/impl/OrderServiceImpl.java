package com.ecommerce.order_service.service.impl;

import com.ecommerce.order_service.dto.OrderRequestDTO;
import com.ecommerce.order_service.dto.OrderResponseDTO;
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

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

  private final OrderRepository orderRepository;
  private final OrderMapper orderMapper;

  @Override
  @Transactional
  public OrderResponseDTO create(OrderRequestDTO orderRequestDTO) {
    Order order = orderMapper.toOrder(orderRequestDTO);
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
