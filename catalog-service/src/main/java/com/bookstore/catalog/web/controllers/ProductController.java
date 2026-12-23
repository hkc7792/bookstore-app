package com.bookstore.catalog.web.controllers;

import com.bookstore.catalog.domain.model.dto.PagedResult;
import com.bookstore.catalog.domain.model.dto.Product;
import com.bookstore.catalog.domain.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public PagedResult<Product> getProducts(@RequestParam(name = "page", defaultValue = "1") int pageNo) {
        return productService.getProducts(pageNo);
    }

    @GetMapping("/{productCode}")
    public  ResponseEntity<Product> getProductByCode(@PathVariable String productCode) {
       return  ResponseEntity.ok(productService.getProductByCode(productCode));
    }
}
