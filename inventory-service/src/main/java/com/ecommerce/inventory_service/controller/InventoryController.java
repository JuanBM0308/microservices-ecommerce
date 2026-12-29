package com.ecommerce.inventory_service.controller;

import com.ecommerce.inventory_service.dto.InventoryRequestDTO;
import com.ecommerce.inventory_service.dto.InventoryResponseDTO;
import com.ecommerce.inventory_service.service.InventoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Validated
@RestController
@RequestMapping(value = "/api/v1/inventory", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class InventoryController {

  private static final String SKU_PATTERN = "^[A-Za-z0-9._-]{3,64}$";
  private static final String INVALID_SKU_MESSAGE =
      "The SKU must be 3-64 characters and contain only letters, numbers, dots, underscores, or hyphens";
  private static final String INVALID_ID_MESSAGE = "The id must be a positive number";

  private final InventoryService inventoryService;

  @GetMapping("/{sku}")
  public boolean isInStock(
      @PathVariable @Pattern(regexp = SKU_PATTERN, message = INVALID_SKU_MESSAGE) String sku,
      @RequestParam @Min(value = 1, message = "The requested quantity must be at least 1")
          Integer quantity) {
    return inventoryService.isInStock(sku, quantity);
  }

  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<InventoryResponseDTO> createInventory(
      @Valid @RequestBody InventoryRequestDTO inventoryRequestDTO) {
    InventoryResponseDTO createdInventory = inventoryService.create(inventoryRequestDTO);
    URI location =
        ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(createdInventory.getId())
            .toUri();

    return ResponseEntity.created(location).body(createdInventory);
  }

  @GetMapping
  public Page<InventoryResponseDTO> getAllInventory(
      @PageableDefault(size = 20, sort = "sku") Pageable pageable) {
    return inventoryService.getAll(pageable);
  }

  @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
  public InventoryResponseDTO updateInventory(
      @PathVariable @Positive(message = INVALID_ID_MESSAGE) Long id,
      @Valid @RequestBody InventoryRequestDTO inventoryRequestDTO) {
    return inventoryService.update(id, inventoryRequestDTO);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteInventory(@PathVariable @Positive(message = INVALID_ID_MESSAGE) Long id) {
    inventoryService.logicalDelete(id);
  }

  @DeleteMapping("/{id}/permanent")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteInventoryPermanently(
      @PathVariable @Positive(message = INVALID_ID_MESSAGE) Long id) {
    inventoryService.delete(id);
  }
}
