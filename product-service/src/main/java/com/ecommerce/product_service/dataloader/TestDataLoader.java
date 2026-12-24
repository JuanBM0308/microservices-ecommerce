package com.ecommerce.product_service.dataloader;

import com.ecommerce.product_service.model.Product;
import com.ecommerce.product_service.repository.ProductRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class TestDataLoader implements CommandLineRunner {

  private final ProductRepository productRepository;

  @Override
  public void run(String... args) throws Exception {
    Product product =
        Product.builder()
            .name("IPhone XX")
            .description("Un cacharro aparentemente bueno para gente pudiente")
            .price(BigDecimal.valueOf(3000))
            .build();

    productRepository.save(product);
    log.info("Saved product {}", product.getName());
  }
}
