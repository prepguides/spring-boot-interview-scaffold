package com.example.interviewscaffold.mapper;

import com.example.interviewscaffold.dto.ProductDto;
import com.example.interviewscaffold.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    
    ProductMapper INSTANCE = Mappers.getMapper(ProductMapper.class);
    
    ProductDto toDto(Product product);
    
    Product toEntity(ProductDto productDto);
    
    List<ProductDto> toDtoList(List<Product> products);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Product toEntityForCreate(ProductDto productDto);
}
