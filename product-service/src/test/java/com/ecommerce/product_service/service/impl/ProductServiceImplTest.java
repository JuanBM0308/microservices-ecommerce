package com.ecommerce.product_service.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ecommerce.product_service.dto.ProductRequestDTO;
import com.ecommerce.product_service.dto.ProductResponseDTO;
import com.ecommerce.product_service.exception.ResourceNotFoundException;
import com.ecommerce.product_service.mapper.ProductMapper;
import com.ecommerce.product_service.model.Product;
import com.ecommerce.product_service.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

  private static final String PRODUCT_ID = "507f1f77bcf86cd799439011";

  @Mock private ProductRepository productRepository;

  private ProductServiceImpl productService;

  @BeforeEach
  void setUp() {
    ProductMapper productMapper = Mappers.getMapper(ProductMapper.class);
    productService = new ProductServiceImpl(productRepository, productMapper);
  }

  @Test
  void createShouldPersistActiveProductAndReturnDto() {
    ProductRequestDTO request =
        new ProductRequestDTO("Laptop", "Gaming laptop", new BigDecimal("1499.99"));
    when(productRepository.save(any(Product.class)))
        .thenAnswer(invocation -> {
          Product product = invocation.getArgument(0);
          product.setId(PRODUCT_ID);
          return product;
        });

    ProductResponseDTO result = productService.create(request);

    assertThat(result.id()).isEqualTo(PRODUCT_ID);
    assertThat(result.name()).isEqualTo("Laptop");
    assertThat(result.description()).isEqualTo("Gaming laptop");
    assertThat(result.price()).isEqualByComparingTo("1499.99");
    verify(productRepository)
        .save(
            org.mockito.ArgumentMatchers.argThat(
                saved -> saved.isActive() && "Laptop".equals(saved.getName())));
  }

  @Test
  void getAllShouldReturnPagedActiveProducts() {
    Product first = product(PRODUCT_ID, "Laptop", "Gaming laptop", "1499.99", true);
    Product second = product("507f1f77bcf86cd799439012", "Mouse", null, "25.50", true);
    Pageable pageable = PageRequest.of(0, 2);
    Page<Product> page = new PageImpl<>(List.of(first, second), pageable, 2);
    when(productRepository.findAllByIsActiveTrue(pageable)).thenReturn(page);

    Page<ProductResponseDTO> result = productService.getAll(pageable);

    assertThat(result.getContent())
        .extracting(ProductResponseDTO::id, ProductResponseDTO::name)
        .containsExactly(tuple(PRODUCT_ID, "Laptop"), tuple("507f1f77bcf86cd799439012", "Mouse"));
    assertThat(result.getTotalElements()).isEqualTo(2);
    verify(productRepository).findAllByIsActiveTrue(pageable);
  }

  @Test
  void getByIdShouldReturnProductWhenActive() {
    Product product = product(PRODUCT_ID, "Laptop", "Gaming laptop", "1499.99", true);
    when(productRepository.findByIdAndIsActiveTrue(PRODUCT_ID)).thenReturn(Optional.of(product));

    ProductResponseDTO result = productService.getById(PRODUCT_ID);

    assertThat(result.id()).isEqualTo(PRODUCT_ID);
    assertThat(result.name()).isEqualTo("Laptop");
    assertThat(result.price()).isEqualByComparingTo("1499.99");
  }

  @Test
  void getByIdShouldThrowWhenProductDoesNotExistOrIsInactive() {
    when(productRepository.findByIdAndIsActiveTrue(PRODUCT_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> productService.getById(PRODUCT_ID))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessageContaining("Product")
        .hasMessageContaining(PRODUCT_ID);
  }

  @Test
  void updateShouldUpdateExistingActiveProduct() {
    Product existing = product(PRODUCT_ID, "Laptop", "Old description", "1499.99", true);
    ProductRequestDTO request =
        new ProductRequestDTO("Laptop Pro", "New description", new BigDecimal("1799.99"));
    when(productRepository.findByIdAndIsActiveTrue(PRODUCT_ID)).thenReturn(Optional.of(existing));
    when(productRepository.save(existing)).thenReturn(existing);

    ProductResponseDTO result = productService.update(PRODUCT_ID, request);

    assertThat(result.id()).isEqualTo(PRODUCT_ID);
    assertThat(result.name()).isEqualTo("Laptop Pro");
    assertThat(result.description()).isEqualTo("New description");
    assertThat(result.price()).isEqualByComparingTo("1799.99");
    assertThat(existing.isActive()).isTrue();
    verify(productRepository).save(existing);
  }

  @Test
  void updateShouldThrowWhenProductDoesNotExistOrIsInactive() {
    ProductRequestDTO request =
        new ProductRequestDTO("Laptop Pro", "New description", new BigDecimal("1799.99"));
    when(productRepository.findByIdAndIsActiveTrue(PRODUCT_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> productService.update(PRODUCT_ID, request))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessageContaining(PRODUCT_ID);
    verify(productRepository, never()).save(any(Product.class));
  }

  @Test
  void logicalDeleteShouldMarkProductInactiveAndSave() {
    Product existing = product(PRODUCT_ID, "Laptop", "Gaming laptop", "1499.99", true);
    when(productRepository.findByIdAndIsActiveTrue(PRODUCT_ID)).thenReturn(Optional.of(existing));

    productService.logicalDelete(PRODUCT_ID);

    assertThat(existing.isActive()).isFalse();
    verify(productRepository).save(existing);
    verify(productRepository, never()).delete(any(Product.class));
  }

  @Test
  void logicalDeleteShouldThrowWhenProductDoesNotExistOrIsInactive() {
    when(productRepository.findByIdAndIsActiveTrue(PRODUCT_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> productService.logicalDelete(PRODUCT_ID))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessageContaining(PRODUCT_ID);
    verify(productRepository, never()).save(any(Product.class));
  }

  @Test
  void deleteShouldHardDeleteExistingProductEvenIfInactive() {
    Product existing = product(PRODUCT_ID, "Laptop", "Gaming laptop", "1499.99", false);
    when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(existing));

    productService.delete(PRODUCT_ID);

    verify(productRepository).delete(existing);
  }

  @Test
  void deleteShouldThrowWhenProductDoesNotExist() {
    when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> productService.delete(PRODUCT_ID))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessageContaining(PRODUCT_ID);
    verify(productRepository, never()).delete(any(Product.class));
  }

  private static Product product(
      String id, String name, String description, String price, boolean active) {
    return Product.builder()
        .id(id)
        .name(name)
        .description(description)
        .price(new BigDecimal(price))
        .isActive(active)
        .build();
  }
}
