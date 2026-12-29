package com.ecommerce.inventory_service.service.impl;

import com.ecommerce.inventory_service.dto.InventoryRequestDTO;
import com.ecommerce.inventory_service.dto.InventoryResponseDTO;
import com.ecommerce.inventory_service.exception.DuplicateResourceException;
import com.ecommerce.inventory_service.exception.ResourceNotFoundException;
import com.ecommerce.inventory_service.mapper.InventoryMapper;
import com.ecommerce.inventory_service.model.Inventory;
import com.ecommerce.inventory_service.repository.InventoryRepository;
import com.ecommerce.inventory_service.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {

  private final InventoryRepository inventoryRepository;
  private final InventoryMapper inventoryMapper;

  @Override
  @Transactional(readOnly = true)
  public boolean isInStock(String sku, Integer quantity) {
    return inventoryRepository
        .findBySku(sku)
        .map(inventory -> inventory.getQuantity() >= quantity)
        .orElse(false);
  }

  @Override
  @Transactional
  public InventoryResponseDTO create(InventoryRequestDTO inventoryRequestDTO) {
    boolean existInventory = inventoryRepository.existsBySku(inventoryRequestDTO.getSku());
    if (existInventory) {
      throw new DuplicateResourceException("inventory", "SKU", inventoryRequestDTO.getSku());
    }

    Inventory inventory = inventoryMapper.toModel(inventoryRequestDTO);
    Inventory savedInventory = inventoryRepository.save(inventory);

    log.info(
        "Inventory created - id={}, isActive={}",
        savedInventory.getId(),
        savedInventory.isActive());

    return inventoryMapper.toDTO(savedInventory);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<InventoryResponseDTO> getAll(Pageable pageable) {
    Page<Inventory> inventory = inventoryRepository.findAllByIsActiveTrue(pageable);
    log.debug("Fetched {} products", inventory.getTotalElements());

    return inventory.map(inventoryMapper::toDTO);
  }

  @Override
  @Transactional
  public InventoryResponseDTO update(Long id, InventoryRequestDTO inventoryRequestDTO) {
    Inventory existingInventory = findActiveInventoryById(id);
    inventoryMapper.updateModelFromRequest(inventoryRequestDTO, existingInventory);
    Inventory updatedInventory = inventoryRepository.save(existingInventory);

    log.info("Inventory updated - id={}", updatedInventory.getId());

    return inventoryMapper.toDTO(updatedInventory);
  }

  @Override
  @Transactional
  public void logicalDelete(Long id) {
    Inventory existingInventory = findActiveInventoryById(id);
    existingInventory.setActive(false);
    inventoryRepository.save(existingInventory);

    log.info("Inventory logically deleted - id={}", id);
  }

  @Override
  @Transactional
  public void delete(Long id) {
    if (!inventoryRepository.existsById(id)) {
      throw new ResourceNotFoundException("Inventory", "id", id);
    }
    inventoryRepository.deleteById(id);

    log.warn("Inventory permanently deleted - id={}", id);
  }

  private Inventory findActiveInventoryById(Long id) {
    return inventoryRepository
        .findByIdAndIsActiveTrue(id)
        .orElseThrow(() -> new ResourceNotFoundException("Inventory", "id", id));
  }
}
