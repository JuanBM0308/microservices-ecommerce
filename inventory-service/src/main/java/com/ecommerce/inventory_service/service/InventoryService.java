package com.ecommerce.inventory_service.service;

import com.ecommerce.inventory_service.dto.InventoryRequestDTO;
import com.ecommerce.inventory_service.dto.InventoryResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface InventoryService {

  boolean isInStock(String sku, Integer quantity);

  InventoryResponseDTO create(InventoryRequestDTO inventoryRequestDTO);

  Page<InventoryResponseDTO> getAll(Pageable pageable);

  InventoryResponseDTO update(Long id, InventoryRequestDTO inventoryRequestDTO);

  void logicalDelete(Long id);

  void delete(Long id);
}
