package com.ecommerce.ecommerce_backend.dto;

import com.ecommerce.ecommerce_backend.model.Category;
import com.ecommerce.ecommerce_backend.elasticsearch.ProductDocument;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Data Transfer Object for a complete search response.
 * This class provides a structured and type-safe way to return search results.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchResponse {
    private List<ProductDocument> products;
    private List<Category> categories;
    private SearchParams searchParams;
}
