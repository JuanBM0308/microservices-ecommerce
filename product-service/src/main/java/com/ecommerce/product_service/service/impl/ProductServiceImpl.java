package com.ecommerce.product_service.service.impl;

import com.ecommerce.product_service.dto.ProductRequestDTO;
import com.ecommerce.product_service.dto.ProductResponseDTO;
import com.ecommerce.product_service.exception.ResourceNotFoundException;
import com.ecommerce.product_service.mapper.ProductMapper;
import com.ecommerce.product_service.model.Product;
import com.ecommerce.product_service.repository.ProductRepository;
import com.ecommerce.product_service.service.ProductService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

  private final ProductRepository productRepository;
  private final ProductMapper productMapper;

  @Override
  public ProductResponseDTO createProduct(ProductRequestDTO productRequestDTO) {
    log.debug(
        "Creating product - name='{}', price={}, hasDescription={}",
        productRequestDTO.name(),
        productRequestDTO.price(),
        productRequestDTO.description() != null && !productRequestDTO.description().isBlank());

    Product product = productMapper.toModel(productRequestDTO);
    Product savedProduct = productRepository.save(product);

    log.info(
        "Product created - id={}, name='{}', price={}",
        savedProduct.getId(),
        savedProduct.getName(),
        savedProduct.getPrice());

    return productMapper.toDTO(savedProduct);
  }

  @Override
  public List<ProductResponseDTO> getProducts() {
    log.debug("Fetching all products");

    List<Product> productList = productRepository.findAll();
    log.debug("Fetched {} products from repository", productList.size());

    return productList.stream().map(productMapper::toDTO).toList();
  }

  @Override
  public ProductResponseDTO getProductById(String id) {
    log.debug("Fetching product - id={}", id);

    Product product =
        productRepository
            .findById(id)
            .orElseThrow(() -> {
              log.warn("Product not found while fetching - id={}", id);
              return new ResourceNotFoundException("Product", "id", id);
            });

    return productMapper.toDTO(product);
  }

  @Override
  public ProductResponseDTO updateProduct(String id, ProductRequestDTO productRequestDTO) {
    log.debug("Updating product - id={}", id);

    Product existingProduct =
        productRepository
            .findById(id)
            .orElseThrow(() -> {
              log.warn("Product not found while updating - id={}", id);
              return new ResourceNotFoundException("Product", "id", id);
            });

    String previousName = existingProduct.getName();
    BigDecimal previousPrice = existingProduct.getPrice();
    String previousDescription = existingProduct.getDescription();

    productMapper.updateModelFromRequest(productRequestDTO, existingProduct);
    Product updatedProduct = productRepository.save(existingProduct);

    String changes =
        buildChangesSummary(
            previousName,
            updatedProduct.getName(),
            previousPrice,
            updatedProduct.getPrice(),
            previousDescription,
            updatedProduct.getDescription());

    log.info("Product updated - id={}, changes=[{}]", updatedProduct.getId(), changes);
    log.debug(
        "Product update details - id={}, beforeName='{}', afterName='{}', beforePrice={}, "
            + "afterPrice={}, descriptionChanged={}",
        updatedProduct.getId(),
        previousName,
        updatedProduct.getName(),
        previousPrice,
        updatedProduct.getPrice(),
        !Objects.equals(previousDescription, updatedProduct.getDescription()));

    return productMapper.toDTO(updatedProduct);
  }

  @Override
  public void deleteProduct(String id) {
    log.debug("Deleting product - id={}", id);

    if (!productRepository.existsById(id)) {
      log.warn("Product not found while deleting - id={}", id);
      throw new ResourceNotFoundException("Product", "id", id);
    }

    productRepository.deleteById(id);
    log.info("Product deleted - id={}", id);
  }

  private String buildChangesSummary(
      String beforeName,
      String afterName,
      BigDecimal beforePrice,
      BigDecimal afterPrice,
      String beforeDescription,
      String afterDescription) {
    List<String> changes = new ArrayList<>();

    if (!Objects.equals(beforeName, afterName)) {
      changes.add("name: '" + beforeName + "' -> '" + afterName + "'");
    }
    if (!Objects.equals(beforePrice, afterPrice)) {
      changes.add("price: " + beforePrice + " -> " + afterPrice);
    }
    if (!Objects.equals(beforeDescription, afterDescription)) {
      changes.add("description: updated");
    }

    return changes.isEmpty() ? "none" : String.join(", ", changes);
  }
}
