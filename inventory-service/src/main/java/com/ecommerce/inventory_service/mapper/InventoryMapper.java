package com.ecommerce.inventory_service.mapper;

import com.ecommerce.inventory_service.dto.InventoryRequestDTO;
import com.ecommerce.inventory_service.dto.InventoryResponseDTO;
import com.ecommerce.inventory_service.model.Inventory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface InventoryMapper {

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "isActive", constant = "true")
  Inventory toModel(InventoryRequestDTO inventoryRequestDTO);

  @Mapping(target = "isActive", source = "active")
  @Mapping(target = "inStock", expression = "java(isInStock(inventory))")
  InventoryResponseDTO toDTO(Inventory inventory);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "active", ignore = true)
  void updateModelFromRequest(
      InventoryRequestDTO inventoryRequestDTO, @MappingTarget Inventory inventory);

  default boolean isInStock(Inventory inventory) {
    return inventory != null && inventory.getQuantity() != null && inventory.getQuantity() > 0;
  }
}
