package com.ecommerce.ecommerce_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for search parameters.
 * Used to encapsulate the parsed components of a search query.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchParams {
    private String keyword;
    private Double priceFilter;
    private String originalQuery;
}
