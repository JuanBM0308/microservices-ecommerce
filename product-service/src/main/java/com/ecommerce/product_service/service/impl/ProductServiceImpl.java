package com.ecommerce.product_service.service.impl;

import com.ecommerce.product_service.dto.ProductRequestDTO;
import com.ecommerce.product_service.dto.ProductResponseDTO;
import com.ecommerce.product_service.mapper.ProductMapper;
import com.ecommerce.product_service.model.Product;
import com.ecommerce.product_service.repository.ProductRepository;
import com.ecommerce.product_service.service.ProductService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

  private final ProductRepository productRepository;
  private final ProductMapper productMapper;

  @Override
  public ProductResponseDTO createProduct(ProductRequestDTO productRequestDTO) {
    Product product = productMapper.toModel(productRequestDTO);
    productRepository.save(product);

    return productMapper.toDTO(product);
  }

  @Override
  public List<ProductResponseDTO> getProducts() {
    List<Product> productList = productRepository.findAll();

    return productList.stream().map(productMapper::toDTO).toList();
  }

  @Override
  public ProductResponseDTO getProductById(String id) {
    return null;
  }

  @Override
  public ProductResponseDTO updateProductById(String id, ProductRequestDTO productRequestDTO) {
    return null;
  }

  @Override
  public void deleteProductById(String id) {

  }
}
