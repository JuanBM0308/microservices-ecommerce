package com.ecommerce.product_service.service.impl;

import com.ecommerce.product_service.dto.ProductRequestDTO;
import com.ecommerce.product_service.dto.ProductResponseDTO;
import com.ecommerce.product_service.exception.ResourceNotFoundException;
import com.ecommerce.product_service.mapper.ProductMapper;
import com.ecommerce.product_service.model.Product;
import com.ecommerce.product_service.repository.ProductRepository;
import com.ecommerce.product_service.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

  private final ProductRepository productRepository;
  private final ProductMapper productMapper;

  @Override
  public ProductResponseDTO create(ProductRequestDTO productRequestDTO) {
    Product product = productMapper.toModel(productRequestDTO);
    Product savedProduct = productRepository.save(product);

    log.info("Product created - id={}, isActive={}", savedProduct.getId(), savedProduct.isActive());

    return productMapper.toDTO(savedProduct);
  }

  @Override
  public Page<ProductResponseDTO> getAll(Pageable pageable) {
    Page<Product> products = productRepository.findAllByIsActiveTrue(pageable);
    log.debug("Fetched {} products", products.getTotalElements());

    return products.map(productMapper::toDTO);
  }

  @Override
  public ProductResponseDTO getById(String id) {
    return productMapper.toDTO(findActiveProductById(id));
  }

  @Override
  public ProductResponseDTO update(String id, ProductRequestDTO productRequestDTO) {
    Product existingProduct = findActiveProductById(id);
    productMapper.updateModelFromRequest(productRequestDTO, existingProduct);
    Product updatedProduct = productRepository.save(existingProduct);

    log.info("Product updated - id={}", updatedProduct.getId());

    return productMapper.toDTO(updatedProduct);
  }

  @Override
  public void logicalDelete(String id) {
    Product existingProduct = findActiveProductById(id);
    existingProduct.setActive(false);
    productRepository.save(existingProduct);

    log.info("Product logically deleted - id={}", id);
  }

  @Override
  public void delete(String id) {
    Product existingProduct =
        productRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
    productRepository.delete(existingProduct);

    log.warn("Product permanently deleted - id={}", id);
  }

  private Product findActiveProductById(String id) {
    return productRepository
        .findByIdAndIsActiveTrue(id)
        .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
  }
}
