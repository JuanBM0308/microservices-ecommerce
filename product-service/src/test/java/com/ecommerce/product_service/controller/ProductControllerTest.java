package com.ecommerce.product_service.controller;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ecommerce.product_service.dto.ProductRequestDTO;
import com.ecommerce.product_service.dto.ProductResponseDTO;
import com.ecommerce.product_service.exception.GlobalControllerAdvice;
import com.ecommerce.product_service.exception.ResourceNotFoundException;
import com.ecommerce.product_service.service.ProductService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProductController.class)
@Import(GlobalControllerAdvice.class)
class ProductControllerTest {

  private static final String PRODUCT_ID = "507f1f77bcf86cd799439011";
  private static final String PRODUCTS_URL = "/api/v1/products";

  @Autowired private MockMvc mockMvc;

  @MockitoBean private ProductService productService;

  @Test
  void createProductShouldReturnCreatedProductAndLocationHeader() throws Exception {
    ProductResponseDTO response =
        new ProductResponseDTO(PRODUCT_ID, "Laptop", "Gaming laptop", new BigDecimal("1499.99"));
    when(productService.create(any(ProductRequestDTO.class))).thenReturn(response);

    mockMvc
        .perform(
            post(PRODUCTS_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"name":"Laptop","description":"Gaming laptop","price":1499.99}
                    """))
        .andExpect(status().isCreated())
        .andExpect(header().string(HttpHeaders.LOCATION, endsWith(PRODUCTS_URL + "/" + PRODUCT_ID)))
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id").value(PRODUCT_ID))
        .andExpect(jsonPath("$.name").value("Laptop"))
        .andExpect(jsonPath("$.description").value("Gaming laptop"))
        .andExpect(jsonPath("$.price").value(1499.99));
  }

  @Test
  void createProductShouldReturnBadRequestWithFieldErrorsWhenPayloadIsInvalid() throws Exception {
    mockMvc
        .perform(
            post(PRODUCTS_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"name":" ","price":-1}
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.title").value("Validation error"))
        .andExpect(jsonPath("$.errors.name").value("The name of the product is required"))
        .andExpect(
            jsonPath("$.errors.price")
                .value("The price of the product must be greater than or equal to zero"))
        .andExpect(jsonPath("$.instance").value(PRODUCTS_URL));

    verifyNoInteractions(productService);
  }

  @Test
  void createProductShouldReturnBadRequestWhenNameContainsControlCharacters() throws Exception {
    mockMvc
        .perform(
            post(PRODUCTS_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"name":"Bad\\u0001Name","price":10.00}
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.errors.name").value("The name cannot contain control characters"));

    verifyNoInteractions(productService);
  }

  @Test
  void createProductShouldReturnBadRequestWhenPayloadContainsUnknownFields() throws Exception {
    mockMvc
        .perform(
            post(PRODUCTS_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"name":"Laptop","price":1499.99,"unknownField":"value"}
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

    verifyNoInteractions(productService);
  }

  @Test
  void createProductShouldReturnBadRequestWhenJsonIsMalformed() throws Exception {
    mockMvc
        .perform(post(PRODUCTS_URL).contentType(MediaType.APPLICATION_JSON).content("{\"name\":"))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

    verifyNoInteractions(productService);
  }

  @Test
  void getAllProductsShouldReturnPagedProducts() throws Exception {
    ProductResponseDTO first =
        new ProductResponseDTO(PRODUCT_ID, "Laptop", "Gaming laptop", new BigDecimal("1499.99"));
    ProductResponseDTO second =
        new ProductResponseDTO("507f1f77bcf86cd799439012", "Mouse", null, new BigDecimal("25.50"));
    Pageable pageable = PageRequest.of(0, 2);
    Page<ProductResponseDTO> page = new PageImpl<>(List.of(first, second), pageable, 2);
    when(productService.getAll(any(Pageable.class))).thenReturn(page);

    mockMvc
        .perform(get(PRODUCTS_URL).param("page", "0").param("size", "2"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content.length()").value(2))
        .andExpect(jsonPath("$.content[0].id").value(PRODUCT_ID))
        .andExpect(jsonPath("$.content[1].name").value("Mouse"))
        .andExpect(jsonPath("$.totalElements").value(2));
  }

  @Test
  void getProductByIdShouldReturnProductWhenItExists() throws Exception {
    ProductResponseDTO response =
        new ProductResponseDTO(PRODUCT_ID, "Laptop", "Gaming laptop", new BigDecimal("1499.99"));
    when(productService.getById(PRODUCT_ID)).thenReturn(response);

    mockMvc
        .perform(get(PRODUCTS_URL + "/" + PRODUCT_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(PRODUCT_ID))
        .andExpect(jsonPath("$.name").value("Laptop"));
  }

  @Test
  void getProductByIdShouldReturnBadRequestWhenIdIsInvalid() throws Exception {
    mockMvc
        .perform(get(PRODUCTS_URL + "/not-a-valid-object-id"))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.title").value("Validation error"))
        .andExpect(
            jsonPath("$.errors.id")
                .value("The id must be a valid 24-character hexadecimal MongoDB ObjectId"));

    verifyNoInteractions(productService);
  }

  @Test
  void getProductByIdShouldReturnNotFoundWhenProductDoesNotExist() throws Exception {
    when(productService.getById(PRODUCT_ID))
        .thenThrow(new ResourceNotFoundException("Product", "id", PRODUCT_ID));

    mockMvc
        .perform(get(PRODUCTS_URL + "/" + PRODUCT_ID))
        .andExpect(status().isNotFound())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.title").value("Resource not found"))
        .andExpect(jsonPath("$.detail").value("Product not found with id: '" + PRODUCT_ID + "'"))
        .andExpect(jsonPath("$.resource").value("Product"))
        .andExpect(jsonPath("$.field").value("id"))
        .andExpect(jsonPath("$.value").value(PRODUCT_ID))
        .andExpect(jsonPath("$.instance").value(PRODUCTS_URL + "/" + PRODUCT_ID));
  }

  @Test
  void updateProductShouldReturnUpdatedProduct() throws Exception {
    ProductResponseDTO response =
        new ProductResponseDTO(PRODUCT_ID, "Laptop Pro", null, new BigDecimal("1799.99"));
    when(productService.update(eq(PRODUCT_ID), any(ProductRequestDTO.class))).thenReturn(response);

    mockMvc
        .perform(
            put(PRODUCTS_URL + "/" + PRODUCT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"name":"Laptop Pro","price":1799.99}
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(PRODUCT_ID))
        .andExpect(jsonPath("$.name").value("Laptop Pro"))
        .andExpect(jsonPath("$.price").value(1799.99));
  }

  @Test
  void deleteProductShouldReturnNoContentAndPerformLogicalDelete() throws Exception {
    mockMvc.perform(delete(PRODUCTS_URL + "/" + PRODUCT_ID)).andExpect(status().isNoContent());

    verify(productService).logicalDelete(PRODUCT_ID);
  }

  @Test
  void deleteProductShouldReturnBadRequestWhenIdIsInvalid() throws Exception {
    mockMvc
        .perform(delete(PRODUCTS_URL + "/invalid"))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

    verifyNoInteractions(productService);
  }

  @Test
  void deleteProductPermanentlyShouldReturnNoContentAndPerformHardDelete() throws Exception {
    mockMvc
        .perform(delete(PRODUCTS_URL + "/" + PRODUCT_ID + "/permanent"))
        .andExpect(status().isNoContent());

    verify(productService).delete(PRODUCT_ID);
  }

  @Test
  void deleteProductPermanentlyShouldReturnBadRequestWhenIdIsInvalid() throws Exception {
    mockMvc
        .perform(delete(PRODUCTS_URL + "/invalid/permanent"))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

    verifyNoInteractions(productService);
  }
}
