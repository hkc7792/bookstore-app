package com.bookstore.catalog.domain.service;

import com.bookstore.catalog.config.ApplicationProperties;
import com.bookstore.catalog.domain.exception.ProductNotFoundException;
import com.bookstore.catalog.domain.model.dto.PagedResult;
import com.bookstore.catalog.domain.model.dto.Product;
import com.bookstore.catalog.domain.model.entity.ProductEntity;
import com.bookstore.catalog.domain.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductService {

    private static final String PRODUCT_NAME = "name";

    private final ProductRepository productRepository;
    private final ApplicationProperties appProps;

    /** Returns a 1-based paginated list of products sorted by name. */
    public PagedResult<Product> getProducts(int pageNo) {
        Sort sort = Sort.by(PRODUCT_NAME).ascending();
        int zeroBasedPage = pageNo <= 1 ? 0 : pageNo - 1;
        Pageable pageable = PageRequest.of(zeroBasedPage, appProps.pageSize(), sort);
        Page<Product> productsPage = productRepository.findAll(pageable).map(ProductService::toProduct);

        return new PagedResult<>(
                productsPage.getContent(),
                productsPage.getTotalElements(),
                productsPage.getNumber() + 1,
                productsPage.getTotalPages(),
                productsPage.isFirst(),
                productsPage.isLast(),
                productsPage.hasNext(),
                productsPage.hasPrevious());
    }

    public Product getProductByCode(String code) {
        return productRepository
                .findByCode(code)
                .map(ProductService::toProduct)
                .orElseThrow(() -> ProductNotFoundException.forCode(code));
    }

    private static Product toProduct(ProductEntity entity) {
        return new Product(
                entity.getCode(), entity.getName(), entity.getDescription(), entity.getImageUrl(), entity.getPrice());
    }
}
