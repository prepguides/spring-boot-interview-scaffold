package com.example.interviewscaffold.service;

import com.example.interviewscaffold.dto.ProductDto;
import com.example.interviewscaffold.entity.Product;
import com.example.interviewscaffold.exception.ResourceNotFoundException;
import com.example.interviewscaffold.mapper.ProductMapper;
import com.example.interviewscaffold.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductService {
    
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    
    public ProductDto createProduct(ProductDto productDto) {
        log.info("Creating product with name: {}", productDto.getName());
        
        Product product = productMapper.toEntityForCreate(productDto);
        Product savedProduct = productRepository.save(product);
        
        log.info("Product created successfully with ID: {}", savedProduct.getId());
        return productMapper.toDto(savedProduct);
    }
    
    @Transactional(readOnly = true)
    public ProductDto getProductById(Long id) {
        log.info("Fetching product with ID: {}", id);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
        
        return productMapper.toDto(product);
    }
    
    @Transactional(readOnly = true)
    public List<ProductDto> getAllProducts() {
        log.info("Fetching all products");
        
        List<Product> products = productRepository.findAll();
        return productMapper.toDtoList(products);
    }
    
    @Transactional(readOnly = true)
    public List<ProductDto> searchProductsByName(String name) {
        log.info("Searching products by name: {}", name);
        
        List<Product> products = productRepository.findByNameContainingIgnoreCase(name);
        return productMapper.toDtoList(products);
    }
    
    @Transactional(readOnly = true)
    public List<ProductDto> searchProductsByKeyword(String keyword) {
        log.info("Searching products by keyword: {}", keyword);
        
        List<Product> products = productRepository.searchByKeyword(keyword);
        return productMapper.toDtoList(products);
    }
    
    @Transactional(readOnly = true)
    public List<ProductDto> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        log.info("Fetching products with price between {} and {}", minPrice, maxPrice);
        
        List<Product> products = productRepository.findByPriceBetween(minPrice, maxPrice);
        return productMapper.toDtoList(products);
    }
    
    @Transactional(readOnly = true)
    public List<ProductDto> getAffordableProducts(BigDecimal maxPrice) {
        log.info("Fetching affordable products under price: {}", maxPrice);
        
        List<Product> products = productRepository.findAffordableProducts(maxPrice);
        return productMapper.toDtoList(products);
    }
    
    @Transactional(readOnly = true)
    public List<ProductDto> getProductsInStock(Integer minQuantity) {
        log.info("Fetching products with stock quantity greater than: {}", minQuantity);
        
        List<Product> products = productRepository.findByStockQuantityGreaterThan(minQuantity);
        return productMapper.toDtoList(products);
    }
    
    public ProductDto updateProduct(Long id, ProductDto productDto) {
        log.info("Updating product with ID: {}", id);
        
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
        
        // Update fields
        existingProduct.setName(productDto.getName());
        existingProduct.setDescription(productDto.getDescription());
        existingProduct.setPrice(productDto.getPrice());
        existingProduct.setStockQuantity(productDto.getStockQuantity());
        existingProduct.setUpdatedAt(LocalDateTime.now());
        
        Product updatedProduct = productRepository.save(existingProduct);
        
        log.info("Product updated successfully with ID: {}", updatedProduct.getId());
        return productMapper.toDto(updatedProduct);
    }
    
    public ProductDto updateProductStock(Long id, Integer newStockQuantity) {
        log.info("Updating stock quantity for product ID: {} to {}", id, newStockQuantity);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
        
        product.setStockQuantity(newStockQuantity);
        product.setUpdatedAt(LocalDateTime.now());
        
        Product updatedProduct = productRepository.save(product);
        
        log.info("Product stock updated successfully for ID: {}", updatedProduct.getId());
        return productMapper.toDto(updatedProduct);
    }
    
    public void deleteProduct(Long id) {
        log.info("Deleting product with ID: {}", id);
        
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found with ID: " + id);
        }
        
        productRepository.deleteById(id);
        log.info("Product deleted successfully with ID: {}", id);
    }
    
    @Transactional(readOnly = true)
    public Long getOutOfStockProductCount() {
        log.info("Counting out of stock products");
        
        return productRepository.countOutOfStockProducts();
    }
}
