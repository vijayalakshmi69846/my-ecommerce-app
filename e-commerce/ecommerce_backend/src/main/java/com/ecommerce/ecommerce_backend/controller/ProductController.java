package com.ecommerce.ecommerce_backend.controller;
import com.ecommerce.ecommerce_backend.elasticsearch.ProductDocument;
import com.ecommerce.ecommerce_backend.model.Product;
import com.ecommerce.ecommerce_backend.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.ecommerce.ecommerce_backend.model.Category;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }
   @GetMapping("/elastic-data")
public ResponseEntity<List<ProductDocument>> getAllElasticProducts() {
    Iterable<ProductDocument> iterable = productService.getAllElasticProducts();
    List<ProductDocument> products = StreamSupport.stream(iterable.spliterator(), false)
                                                   .collect(Collectors.toList());
    return ResponseEntity.ok(products);
}
    @GetMapping("/sync-elastic")
public ResponseEntity<String> syncElasticsearch() {
    productService.syncAllProductsToElasticsearch();
    return ResponseEntity.ok("Elasticsearch synced.");
}

    @GetMapping
public ResponseEntity<Page<Product>> getAllProducts(Pageable pageable) {
    Page<Product> products = productService.findAllProducts(pageable);
    return ResponseEntity.ok(products);
}
@GetMapping("/search")
public ResponseEntity<?> searchProducts(
        @RequestParam(required = false) String query,
        @RequestParam(required = false) Double maxPrice) {

    List<ProductDocument> products = productService.searchProducts(query, maxPrice);
    List<Category> categories = productService.searchCategories(query);

    Map<String, Object> response = new HashMap<>();
    response.put("products", products);
    response.put("categories", categories);

    return ResponseEntity.ok(response);
}



    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Product>> getProductsByCategoryId(@PathVariable Long categoryId) {
        List<Product> products = productService.findProductsByCategoryId(categoryId);
        return ResponseEntity.ok(products);
    }
}
