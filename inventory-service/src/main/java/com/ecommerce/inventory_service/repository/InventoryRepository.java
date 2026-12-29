package com.ecommerce.inventory_service.repository;

import com.ecommerce.inventory_service.model.Inventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

  Page<Inventory> findAllByIsActiveTrue(Pageable pageable);

  Optional<Inventory> findByIdAndIsActiveTrue(Long id);

  Optional<Inventory> findBySku(String sku);

  boolean existsBySku(String sku);
}
