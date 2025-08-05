package com.ecommerce.ecommerce_backend.dto;

import com.ecommerce.ecommerce_backend.model.Category;
import com.ecommerce.ecommerce_backend.model.Product;
import lombok.Data;
import java.util.List;

/**
 * A DTO to hold the results of a search query, containing both
 * a list of categories and a list of products.
 */
@Data
public class SearchResultsDto {
    private List<Category> categories;
    private List<Product> products;
}
