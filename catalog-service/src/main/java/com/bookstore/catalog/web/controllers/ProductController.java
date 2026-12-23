package com.bookstore.catalog.web.controllers;

import com.bookstore.catalog.domain.model.dto.PagedResult;
import com.bookstore.catalog.domain.model.dto.Product;
import com.bookstore.catalog.domain.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public PagedResult<Product> getProducts(@RequestParam(name = "page", defaultValue = "1") int pageNo) {
        return productService.getProducts(pageNo);
    }

    @GetMapping
    public  ResponseEntity<Product> getProductByCode(@RequestParam(name="code", defaultValue = "0") String productCode) {
       return  ResponseEntity.ok(productService.getProductByCode(productCode));
    }
}
