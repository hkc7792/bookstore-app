package com.bookstore.catalog.web.controllers;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bookstore.catalog.domain.model.dto.PagedResult;
import com.bookstore.catalog.domain.model.dto.Product;
import com.bookstore.catalog.domain.service.ProductService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProductController.class)
class ProductControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void shouldReturnFirstPageByDefault() throws Exception {
        PagedResult<Product> result = new PagedResult<>(
                List.of(new Product(
                        "P100",
                        "The Hunger Games",
                        "Winning will make you famous.",
                        "https://example.com/p100.jpg",
                        new BigDecimal("34.0"))),
                15,
                1,
                2,
                true,
                false,
                true,
                false);
        when(productService.getProducts(1)).thenReturn(result);

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].code").value("P100"))
                .andExpect(jsonPath("$.data[0].name").value("The Hunger Games"))
                .andExpect(jsonPath("$.data[0].price").value(34.0))
                .andExpect(jsonPath("$.totalElements").value(15))
                .andExpect(jsonPath("$.pageNumber").value(1))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.isFirst").value(true))
                .andExpect(jsonPath("$.isLast").value(false))
                .andExpect(jsonPath("$.hasNext").value(true))
                .andExpect(jsonPath("$.hasPrevious").value(false));
    }

    @Test
    void shouldPassRequestedPageNumber() throws Exception {
        PagedResult<Product> result = new PagedResult<>(List.of(), 15, 2, 2, false, true, false, true);
        when(productService.getProducts(2)).thenReturn(result);

        mockMvc.perform(get("/api/products").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pageNumber").value(2))
                .andExpect(jsonPath("$.isLast").value(true))
                .andExpect(jsonPath("$.hasPrevious").value(true));
    }
}
