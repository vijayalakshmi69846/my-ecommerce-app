package com.ecommerce.ecommerce_backend.service;

import com.ecommerce.ecommerce_backend.elasticsearch.ProductDocument;
import com.ecommerce.ecommerce_backend.elasticsearch.ProductSearchRepository;
import com.ecommerce.ecommerce_backend.model.Product;
import com.ecommerce.ecommerce_backend.repository.ProductRepository;
import com.ecommerce.ecommerce_backend.model.Category;
import com.ecommerce.ecommerce_backend.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import java.util.Collections;
import java.util.Arrays;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductSearchRepository productSearchRepository;
    private final ElasticsearchOperations elasticsearchOperations;
    private final CategoryRepository categoryRepository;

    @Autowired
    public ProductService(ProductRepository productRepository,
                         ProductSearchRepository productSearchRepository,
                         ElasticsearchOperations elasticsearchOperations,
                         CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.productSearchRepository = productSearchRepository;
        this.elasticsearchOperations = elasticsearchOperations;
        this.categoryRepository = categoryRepository;
    }

    /**
     * SAFE INITIALIZATION - Only sync if Elasticsearch is available
     */
    @PostConstruct
    public void setupInitialIndex() {
        try {
            // Check if Elasticsearch is available and index exists
            if (elasticsearchOperations.indexOps(ProductDocument.class).exists()) {
                System.out.println("Elasticsearch index already exists, skipping initial sync");
            } else {
                System.out.println("Creating Elasticsearch index...");
                elasticsearchOperations.indexOps(ProductDocument.class).create();
                syncAllProductsToElasticsearch();
            }
        } catch (Exception e) {
            System.err.println("Elasticsearch not available during startup: " + e.getMessage());
            System.err.println("Application will continue without Elasticsearch features");
        }
    }

    public Page<Product> findAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    public List<Product> findProductsByCategoryId(Long categoryId) {
        return productRepository.findByCategory_CategoryId(categoryId);
    }

    public Iterable<ProductDocument> getAllElasticProducts() {
        try {
            return productSearchRepository.findAll();
        } catch (Exception e) {
            System.err.println("Error accessing Elasticsearch: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * SAFE SEARCH METHOD with Elasticsearch error handling
     */
    public List<ProductDocument> searchProducts(String keyword, Double maxPrice) {
        System.out.println("=== PRODUCT SERVICE SEARCH DEBUG START ===");
        System.out.println("Input - keyword: '" + keyword + "', maxPrice: " + maxPrice);

        try {
            // Get all products from Elasticsearch
            List<ProductDocument> allProducts = StreamSupport.stream(
                productSearchRepository.findAll().spliterator(), false)
                .collect(Collectors.toList());

            System.out.println("Total products in index: " + allProducts.size());

            // If no filters applied, return all products
            if ((keyword == null || keyword.isBlank()) && maxPrice == null) {
                System.out.println("No filters applied, returning all products");
                return allProducts;
            }

            // Apply filters
            List<ProductDocument> results = allProducts.stream()
                .filter(product -> {
                    boolean keywordMatch = true;
                    boolean priceMatch = true;

                    // Keyword matching
                    if (keyword != null && !keyword.isBlank()) {
                        String searchText = buildSearchText(product).toLowerCase();
                        String[] terms = keyword.toLowerCase().split("\\s+");

                        keywordMatch = Arrays.stream(terms)
                            .anyMatch(term -> searchText.contains(term));

                        System.out.println("🔍 KEYWORD MATCH: Product: " + product.getProductName() +
                            " | Search Text: '" + searchText +
                            "' | Keyword match for '" + keyword + "': " + keywordMatch);
                    }

                    // Price filtering
                    if (maxPrice != null) {
                        Double productPrice = product.getProductPrice();

                        if (productPrice == null) {
                            priceMatch = false;
                            System.out.println("🔍 PRICE CHECK: " + product.getProductName() +
                                " | Price: NULL | Max: $" + maxPrice + " | Match: false (null price)");
                        } else {
                            priceMatch = productPrice <= maxPrice;
                            System.out.println("🔍 PRICE CHECK: " + product.getProductName() +
                                " | Price: $" + productPrice + " | Max: $" + maxPrice + " | Match: " + priceMatch);
                        }
                    } else {
                        System.out.println("🔍 NO PRICE FILTER for: " + product.getProductName());
                    }

                    boolean finalMatch = keywordMatch && priceMatch;
                    if (finalMatch) {
                        System.out.println("✅ INCLUDED: " + product.getProductName());
                    } else {
                        System.out.println("❌ EXCLUDED: " + product.getProductName() +
                            " (keywordMatch: " + keywordMatch + ", priceMatch: " + priceMatch + ")");
                    }

                    return finalMatch;
                })
                .collect(Collectors.toList());

            System.out.println("=== PRODUCT SERVICE SEARCH RESULT: " + results.size() + " products ===");
            results.forEach(p -> System.out.println("  ✓ " + p.getProductName() + " - ₹" + p.getProductPrice()));
            System.out.println("=== PRODUCT SERVICE SEARCH DEBUG END ===");

            return results;

        } catch (Exception e) {
            System.err.println("Error during Elasticsearch search: " + e.getMessage());
            System.err.println("Falling back to database search...");

            // Fallback to database search
            return fallbackDatabaseSearch(keyword, maxPrice);
        }
    }

    /**
     * Fallback search using database when Elasticsearch is not available
     */
    private List<ProductDocument> fallbackDatabaseSearch(String keyword, Double maxPrice) {
        try {
            System.out.println("--- FALLBACK DATABASE SEARCH START ---");
            List<Product> products = productRepository.findAll();
            System.out.println("Total products in database: " + products.size());

            List<ProductDocument> results = products.stream()
                .filter(product -> {
                    boolean keywordMatch = true;
                    boolean priceMatch = true;

                    if (keyword != null && !keyword.isBlank()) {
                        String searchText = buildDatabaseSearchText(product).toLowerCase();
                        String[] terms = keyword.toLowerCase().split("\\s+");
                        keywordMatch = Arrays.stream(terms)
                        .anyMatch(term -> searchText.contains(term));
                        System.out.println("  - DB search for '" + product.getProductName() + "' | Keyword match: " + keywordMatch);
                    }

                    if (maxPrice != null) {
                        priceMatch = product.getProductPrice() <= maxPrice;
                        System.out.println("  - DB search for '" + product.getProductName() + "' | Price match (≤" + maxPrice + "): " + priceMatch);
                    }

                    return keywordMatch && priceMatch;
                })
                .map(this::convertToProductDocument)
                .collect(Collectors.toList());
            System.out.println("--- FALLBACK DATABASE SEARCH RESULT: " + results.size() + " products ---");
            return results;

        } catch (Exception e) {
            System.err.println("Database fallback also failed: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Helper method to build searchable text from product
     */
    private String buildSearchText(ProductDocument product) {
        StringBuilder searchText = new StringBuilder();

        if (product.getProductName() != null) {
            searchText.append(product.getProductName()).append(" ");
        }
        if (product.getProductDescription() != null) {
            searchText.append(product.getProductDescription()).append(" ");
        }
        if (product.getCategoryName() != null) {
            searchText.append(product.getCategoryName()).append(" ");
        }

        return searchText.toString().trim();
    }

    /**
     * Helper method to build searchable text from database product
     */
    private String buildDatabaseSearchText(Product product) {
        StringBuilder searchText = new StringBuilder();

        if (product.getProductName() != null) {
            searchText.append(product.getProductName()).append(" ");
        }
        if (product.getProductDescription() != null) {
            searchText.append(product.getProductDescription()).append(" ");
        }
        if (product.getCategory() != null && product.getCategory().getName() != null) {
            searchText.append(product.getCategory().getName()).append(" ");
        }

        return searchText.toString().trim();
    }

    /**
     * Convert Product entity to ProductDocument
     */
    private ProductDocument convertToProductDocument(Product product) {
        ProductDocument doc = new ProductDocument();
        doc.setId(String.valueOf(product.getProductId()));
        doc.setProductName(product.getProductName());
        doc.setProductDescription(product.getProductDescription());
        doc.setProductPrice(product.getProductPrice());
        doc.setProductQuantity(product.getProductQuantity());
        doc.setProductImage(product.getProductImage());

        if (product.getCategory() != null) {
            doc.setCategoryName(product.getCategory().getName());
        } else {
            doc.setCategoryName("uncategorized");
        }

        return doc;
    }
    public List<Category> searchCategories(String query) {
        if (query == null || query.isBlank()) {
            return Collections.emptyList();
        }
        return categoryRepository.findByNameContainingIgnoreCase(query);
    }

    /**
     * SAFE Elasticsearch sync method
     */
    public void syncAllProductsToElasticsearch() {
        try {
            System.out.println("=== ELASTICSEARCH SYNC START ===");

            List<Product> allProducts = productRepository.findAll();
            System.out.println("Found " + allProducts.size() + " products in database");

         List<ProductDocument> documents = allProducts.stream().map(product -> {
                ProductDocument doc = new ProductDocument();
                doc.setId(String.valueOf(product.getProductId()));
                doc.setProductName(product.getProductName());
                doc.setProductDescription(product.getProductDescription());
                if (product.getCategory() != null) {
                    doc.setCategoryName(product.getCategory().getName());
                }
                doc.setProductPrice(product.getProductPrice());
                doc.setProductQuantity(product.getProductQuantity());
                doc.setProductImage(product.getProductImage());
                return doc;
            }).collect(Collectors.toList());

            productSearchRepository.saveAll(documents);
            System.out.println("Successfully indexed " + documents.size() + " documents to Elasticsearch.");
            System.out.println("=== ELASTICSEARCH SYNC END ===");

        } catch (Exception e) {
            System.err.println("Failed to sync products to Elasticsearch: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to sync products to Elasticsearch", e);
        }
    }

    /**
     * Debug method to check what's in your Elasticsearch index
     */
    public void debugElasticsearchData() {
        try {
            System.out.println("=== ELASTICSEARCH DEBUG ===");
            List<ProductDocument> allDocs = StreamSupport.stream(
                productSearchRepository.findAll().spliterator(), false)
                .collect(Collectors.toList());

            System.out.println("Total documents in index: " + allDocs.size());

            for (ProductDocument doc : allDocs.subList(0, Math.min(10, allDocs.size()))) {
                System.out.println("Document ID: " + doc.getId());
                System.out.println("  Name: '" + doc.getProductName() + "'");
                System.out.println("  Description: '" + doc.getProductDescription() + "'");
                System.out.println("  Category: '" + doc.getCategoryName() + "'");
                System.out.println("  Price: $" + doc.getProductPrice() + " (Type: " +
                    (doc.getProductPrice() != null ? doc.getProductPrice().getClass().getSimpleName() : "null") + ")");
                System.out.println("--");
            }
            System.out.println("=== END DEBUG ===");
        } catch (Exception e) {
            System.err.println("Error debugging Elasticsearch data: " + e.getMessage());
        }
    }
}
