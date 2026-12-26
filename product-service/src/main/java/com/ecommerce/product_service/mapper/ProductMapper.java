package com.ecommerce.product_service.mapper;

import com.ecommerce.product_service.dto.ProductRequestDTO;
import com.ecommerce.product_service.dto.ProductResponseDTO;
import com.ecommerce.product_service.model.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ProductMapper {

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "isActive", constant = "true")
  Product toModel(ProductRequestDTO productRequestDTO);

  ProductResponseDTO toDTO(Product product);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "active", ignore = true)
  void updateModelFromRequest(ProductRequestDTO productRequestDTO, @MappingTarget Product product);
}
