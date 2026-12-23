package com.bookstore.catalog.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bookstore.catalog.config.ApplicationProperties;
import com.bookstore.catalog.domain.exception.ProductNotFoundException;
import com.bookstore.catalog.domain.model.dto.PagedResult;
import com.bookstore.catalog.domain.model.dto.Product;
import com.bookstore.catalog.domain.model.entity.ProductEntity;
import com.bookstore.catalog.domain.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class ProductServiceTests {

    @Mock
    private ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository, new ApplicationProperties(10));
    }

    @Test
    void shouldMapPageAndNormalizeNonPositivePageNumbersToFirstPage() {
        ProductEntity entity = new ProductEntity(
                1L, "P100", "The Hunger Games", "Description", "https://example.com/p100.jpg", new BigDecimal("34.0"));
        Pageable requestedPageable = PageRequest.of(0, 10, Sort.by("name").ascending());
        when(productRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(entity), requestedPageable, 15));

        PagedResult<Product> result = productService.getProducts(0);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(productRepository).findAll(pageableCaptor.capture());
        assertThat(pageableCaptor.getValue().getPageNumber()).isZero();
        assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(10);
        assertThat(pageableCaptor.getValue().getSort())
                .isEqualTo(Sort.by("name").ascending());

        assertThat(result.data()).hasSize(1);
        assertThat(result.data().getFirst().code()).isEqualTo("P100");
        assertThat(result.pageNumber()).isEqualTo(1);
        assertThat(result.totalElements()).isEqualTo(15);
        assertThat(result.totalPages()).isEqualTo(2);
        assertThat(result.isFirst()).isTrue();
        assertThat(result.hasNext()).isTrue();
    }

    @Test
    void shouldReturnProductWhenCodeExists() {
        String code = "P100";
        ProductEntity entity = new ProductEntity(
                1L,
                code,
                "The Hunger Games",
                "Winning will make you famous. Losing means certain death...",
                "https://images.gr-assets.com/books/1447303603l/2767052.jpg",
                new BigDecimal("34.0"));

        when(productRepository.findByCode(code)).thenReturn(Optional.of(entity));

        Product product = productService.getProductByCode(code);

        assertThat(product).isNotNull();
        assertThat(product.code()).isEqualTo(code);
        assertThat(product.name()).isEqualTo("The Hunger Games");
        assertThat(product.description()).isEqualTo("Winning will make you famous. Losing means certain death...");
        assertThat(product.imageUrl()).isEqualTo("https://images.gr-assets.com/books/1447303603l/2767052.jpg");
        assertThat(product.price()).isEqualByComparingTo("34.0");
        verify(productRepository).findByCode(code);
    }

    @Test
    void shouldThrowProductNotFoundExceptionWhenCodeDoesNotExist() {
        String invalidCode = "INVALID_CODE";
        when(productRepository.findByCode(invalidCode)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductByCode(invalidCode))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("Product with code " + invalidCode + " not found.");

        verify(productRepository).findByCode(invalidCode);
    }


}
