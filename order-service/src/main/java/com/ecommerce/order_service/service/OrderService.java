package com.ecommerce.order_service.service;

import com.ecommerce.order_service.dto.OrderRequestDTO;
import com.ecommerce.order_service.dto.OrderResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {

  OrderResponseDTO create(OrderRequestDTO orderRequestDTO);

  Page<OrderResponseDTO> getAll(Pageable pageable);

  OrderResponseDTO getById(Long id);

  void delete(Long id);
}
