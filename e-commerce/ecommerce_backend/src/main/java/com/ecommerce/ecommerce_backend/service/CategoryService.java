package com.ecommerce.ecommerce_backend.service;

import com.ecommerce.ecommerce_backend.model.Category;
import com.ecommerce.ecommerce_backend.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Autowired
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /**
     * Finds a paginated list of all categories.
     * @param pageable pagination information
     * @return a page of categories
     */
    public Page<Category> findAll(Pageable pageable) {
        return categoryRepository.findAll(pageable);
    }

    /**
     * Searches for categories by name or description using a custom query.
     * @param query the search term
     * @return a list of matching categories
     */
    public List<Category> searchCategories(String query) {
        return categoryRepository.searchCategories(query);
    }
}
