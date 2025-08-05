package com.ecommerce.ecommerce_backend.repository;

import com.ecommerce.ecommerce_backend.model.Product;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategory_CategoryId(Long categoryId);

    @Query("SELECT p FROM Product p WHERE " +
           "LOWER(p.productName) LIKE %:keyword% OR " +
           "LOWER(p.productDescription) LIKE %:keyword% OR " +
           "LOWER(p.category.name) LIKE %:keyword%")
    List<Product> searchProducts(@Param("keyword") String keyword);

    @Query("SELECT p FROM Product p WHERE " +
           "(LOWER(p.productName) LIKE %:keyword% OR " +
           "LOWER(p.productDescription) LIKE %:keyword% OR " +
           "LOWER(p.category.name) LIKE %:keyword%) AND " +
           "p.productPrice <= :price")
    List<Product> searchProductsWithPrice(@Param("keyword") String keyword,
                                          @Param("price") Double price);

    List<Product> findByCategory_NameIgnoreCaseAndProductPriceLessThanEqual(String categoryName, Double price);

    default List<Product> searchProductsByKeywordAndPrice(String keyword, Double price) {
        return searchProductsWithPrice(keyword, price);
    }

    default List<Product> searchProductsByKeyword(String keyword) {
        return searchProducts(keyword);
    }
}
