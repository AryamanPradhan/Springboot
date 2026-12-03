package com.ecommerce.ecom.service;

import com.ecommerce.ecom.dto.CategoryRequest;
import com.ecommerce.ecom.entity.Category;
import com.ecommerce.ecom.exception.DuplicateResourceException;
import com.ecommerce.ecom.exception.ResourceNotFoundException;
import com.ecommerce.ecom.repository.CategoryRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class CategoryService  {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    public Category getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id " + id));
    }

    public Category create(@NonNull CategoryRequest request) {
        if (categoryRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Category already exists: " + request.getName());
        }
        return categoryRepository.save(new Category(request.getName()));
    }
}

