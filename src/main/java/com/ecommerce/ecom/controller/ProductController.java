package com.ecommerce.ecom.controller;

import com.ecommerce.ecom.dto.ProductRequest;
import com.ecommerce.ecom.dto.ProductResponse;
import com.ecommerce.ecom.entity.Product;
import com.ecommerce.ecom.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;


//Continue Here

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    public ProductController(ProductService productService) {
        this.productService = productService;
    }


    @GetMapping
    public PagedModel<ProductResponse> getAll(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {

        Page<ProductResponse> page = productService
                .search(categoryId,minPrice,maxPrice,pageable)
                .map(this::toResponse);
        return new PagedModel<>(page);
    }



    @GetMapping("/{id}")
    public ProductResponse getById(@PathVariable Long id){
        return toResponse(productService.getById(id));
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(productService.create(request)));
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Long id,@Valid @RequestBody ProductRequest request){
        return  toResponse(productService.update(id,request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id){
        productService.delete(id);
    }

    private  ProductResponse toResponse(Product p){
        return new ProductResponse(p.getId(), p.getName(), p.getPrice(), p.getStock());
    }


}
