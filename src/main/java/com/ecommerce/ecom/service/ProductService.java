package com.ecommerce.ecom.service;

import com.ecommerce.ecom.dto.ProductRequest;
import com.ecommerce.ecom.entity.Product;
import com.ecommerce.ecom.exception.ResourceNotFoundException;
import com.ecommerce.ecom.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    public ProductService(ProductRepository productRepository, CategoryService categoryService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
    }

    public Page<Product> search(Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        BigDecimal min = minPrice != null ? minPrice : BigDecimal.ZERO;
        BigDecimal max = maxPrice != null ? maxPrice : new BigDecimal("999999999");
        if (categoryId == null) {
            return productRepository.findByPriceBetween(min, max, pageable);
        }
        return productRepository.findByCategoryIdAndPriceBetween(categoryId, min, max, pageable);
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + id));
    }

    public Product create(ProductRequest request) {
        Product product = new Product(request.getName(), request.getPrice(), request.getStock());
        if (request.getCategoryId() != null) {
            product.setCategory(categoryService.getById(request.getCategoryId()));
        }
        return productRepository.save(product);
    }

    public Product update(Long id, ProductRequest request) {
        Product existing = getById(id);
        existing.setName(request.getName());
        existing.setPrice(request.getPrice());
        existing.setStock(request.getStock());
        if (request.getCategoryId() != null) {
            existing.setCategory(categoryService.getById(request.getCategoryId()));
        }
        return productRepository.save(existing);
    }

    public void delete(Long id) {
        productRepository.delete(getById(id));
    }
}