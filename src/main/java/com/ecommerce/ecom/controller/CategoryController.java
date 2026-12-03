package com.ecommerce.ecom.controller;

import com.ecommerce.ecom.dto.CategoryRequest;
import com.ecommerce.ecom.dto.CategoryResponse;
import com.ecommerce.ecom.entity.Category;
import com.ecommerce.ecom.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService){
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<CategoryResponse> getAll() {
        return categoryService.getAll().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public CategoryResponse getById(@PathVariable Long id){
        return toResponse(categoryService.getById(id));
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CategoryRequest request){
      return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(categoryService.create(request)));
    }


    private CategoryResponse toResponse(Category c){
        return new CategoryResponse(c.getId(), c.getName());
    }

}
