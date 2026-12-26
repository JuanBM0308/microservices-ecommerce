package com.ecommerce.product_service.controller;

import com.ecommerce.product_service.dto.ProductRequestDTO;
import com.ecommerce.product_service.dto.ProductResponseDTO;
import com.ecommerce.product_service.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping(value = "/api/v1/products", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class ProductController {

  private static final String OBJECT_ID_PATTERN = "^[0-9a-fA-F]{24}$";
  private static final String INVALID_ID_MESSAGE =
      "The id must be a valid 24-character hexadecimal MongoDB ObjectId";

  private final ProductService productService;

  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<ProductResponseDTO> createProduct(
      @Valid @RequestBody ProductRequestDTO productRequestDTO) {
    ProductResponseDTO createdProduct = productService.create(productRequestDTO);
    URI location =
        ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(createdProduct.id())
            .toUri();

    return ResponseEntity.created(location).body(createdProduct);
  }

  @GetMapping
  public Page<ProductResponseDTO> getAllProducts(
      @PageableDefault(size = 20, sort = "name") Pageable pageable) {
    return productService.getAll(pageable);
  }

  @GetMapping("/{id}")
  public ProductResponseDTO getProductById(
      @PathVariable @Pattern(regexp = OBJECT_ID_PATTERN, message = INVALID_ID_MESSAGE) String id) {
    return productService.getById(id);
  }

  @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ProductResponseDTO updateProduct(
      @PathVariable @Pattern(regexp = OBJECT_ID_PATTERN, message = INVALID_ID_MESSAGE) String id,
      @Valid @RequestBody ProductRequestDTO productRequestDTO) {
    return productService.update(id, productRequestDTO);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteProduct(
      @PathVariable @Pattern(regexp = OBJECT_ID_PATTERN, message = INVALID_ID_MESSAGE) String id) {
    productService.logicalDelete(id);
  }

  @DeleteMapping("/{id}/permanent")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteProductPermanently(
      @PathVariable @Pattern(regexp = OBJECT_ID_PATTERN, message = INVALID_ID_MESSAGE) String id) {
    productService.delete(id);
  }
}
