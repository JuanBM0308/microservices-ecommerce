package com.ecommerce.product_service.service;

import com.ecommerce.product_service.dto.ProductRequestDTO;
import com.ecommerce.product_service.dto.ProductResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {

  ProductResponseDTO create(ProductRequestDTO productRequestDTO);

  Page<ProductResponseDTO> getAll(Pageable pageable);

  ProductResponseDTO getById(String id);

  ProductResponseDTO update(String id, ProductRequestDTO productRequestDTO);

  void logicalDelete(String id);

  void delete(String id);
}
