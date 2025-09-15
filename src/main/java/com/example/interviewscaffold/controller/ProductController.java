package com.example.interviewscaffold.controller;

import com.example.interviewscaffold.dto.ProductDto;
import com.example.interviewscaffold.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ProductController {
    
    private final ProductService productService;
    
    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@Valid @RequestBody ProductDto productDto) {
        log.info("Creating new product: {}", productDto.getName());
        ProductDto createdProduct = productService.createProduct(productDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long id) {
        log.info("Fetching product with ID: {}", id);
        ProductDto product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }
    
    @GetMapping
    public ResponseEntity<List<ProductDto>> getAllProducts() {
        log.info("Fetching all products");
        List<ProductDto> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/search/name")
    public ResponseEntity<List<ProductDto>> searchProductsByName(@RequestParam String name) {
        log.info("Searching products by name: {}", name);
        List<ProductDto> products = productService.searchProductsByName(name);
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/search/keyword")
    public ResponseEntity<List<ProductDto>> searchProductsByKeyword(@RequestParam String keyword) {
        log.info("Searching products by keyword: {}", keyword);
        List<ProductDto> products = productService.searchProductsByKeyword(keyword);
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/price-range")
    public ResponseEntity<List<ProductDto>> getProductsByPriceRange(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice) {
        log.info("Fetching products with price between {} and {}", minPrice, maxPrice);
        List<ProductDto> products = productService.getProductsByPriceRange(minPrice, maxPrice);
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/affordable")
    public ResponseEntity<List<ProductDto>> getAffordableProducts(@RequestParam BigDecimal maxPrice) {
        log.info("Fetching affordable products under price: {}", maxPrice);
        List<ProductDto> products = productService.getAffordableProducts(maxPrice);
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/in-stock")
    public ResponseEntity<List<ProductDto>> getProductsInStock(@RequestParam(defaultValue = "0") Integer minQuantity) {
        log.info("Fetching products with stock quantity greater than: {}", minQuantity);
        List<ProductDto> products = productService.getProductsInStock(minQuantity);
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/out-of-stock-count")
    public ResponseEntity<Long> getOutOfStockProductCount() {
        log.info("Fetching out of stock product count");
        Long count = productService.getOutOfStockProductCount();
        return ResponseEntity.ok(count);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductDto productDto) {
        log.info("Updating product with ID: {}", id);
        ProductDto updatedProduct = productService.updateProduct(id, productDto);
        return ResponseEntity.ok(updatedProduct);
    }
    
    @PatchMapping("/{id}/stock")
    public ResponseEntity<ProductDto> updateProductStock(
            @PathVariable Long id,
            @RequestParam Integer stockQuantity) {
        log.info("Updating stock quantity for product ID: {} to {}", id, stockQuantity);
        ProductDto updatedProduct = productService.updateProductStock(id, stockQuantity);
        return ResponseEntity.ok(updatedProduct);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        log.info("Deleting product with ID: {}", id);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
