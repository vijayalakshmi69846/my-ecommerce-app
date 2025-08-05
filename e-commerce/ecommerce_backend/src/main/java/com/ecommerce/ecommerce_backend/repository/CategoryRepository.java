package com.ecommerce.ecommerce_backend.repository;

import com.ecommerce.ecommerce_backend.model.Category;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    @Query("SELECT c FROM Category c WHERE LOWER(c.name) LIKE %:keyword%")
    List<Category> searchCategories(@Param("keyword") String keyword);
    List<Category> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String name, String description);
    List<Category> findByNameContainingIgnoreCase(String name);
}
