package com.ecommerce.ecommerce_backend.controller;

import com.ecommerce.ecommerce_backend.model.Category;
import com.ecommerce.ecommerce_backend.elasticsearch.ProductDocument;
import com.ecommerce.ecommerce_backend.repository.CategoryRepository;
import com.ecommerce.ecommerce_backend.service.ProductService;
import com.ecommerce.ecommerce_backend.dto.SearchParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@RestController
@RequestMapping("/api/search")
@CrossOrigin(origins = "http://localhost:3000")
public class SearchController {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductService productService;

    /**
     * MAIN SEARCH ENDPOINT with comprehensive debugging
     */
    @GetMapping
    public Map<String, Object> search(@RequestParam("query") String query) {
        System.out.println("DEBUG ===== MAIN SEARCH START =====");
        System.out.println("DEBUG RAW QUERY: '" + query + "'");

        // Parse search query
        SearchParams searchParams = parseSearchQuery(query);

        System.out.println("DEBUG AFTER PARSING:");
        System.out.println("DEBUG   - keyword: '" + searchParams.getKeyword() + "'");
        System.out.println("DEBUG   - priceFilter: " + searchParams.getPriceFilter());
        System.out.println("DEBUG   - originalQuery: '" + searchParams.getOriginalQuery() + "'");

        // Get parameters to pass to service
        String keywordToPass = searchParams.getKeyword();
        Double priceToPass = searchParams.getPriceFilter();

        System.out.println("DEBUG PASSING TO SERVICE:");
        System.out.println("DEBUG   - keywordToPass: '" + keywordToPass + "'");
        System.out.println("DEBUG   - priceToPass: " + priceToPass);
        System.out.println("DEBUG ===== CALLING PRODUCT SERVICE =====");

        // Call the service method
        List<ProductDocument> products = productService.searchProducts(keywordToPass, priceToPass);

        System.out.println("DEBUG ===== SERVICE RETURNED =====");
        System.out.println("DEBUG Number of products returned: " + products.size());

        // Search for categories if keyword exists
        List<Category> categories = Collections.emptyList();
        if (keywordToPass != null && !keywordToPass.isBlank()) {
            categories = categoryRepository.findByNameContainingIgnoreCase(keywordToPass);
        }

        // Build response
        Map<String, Object> result = new HashMap<>();
        result.put("products", products);
        result.put("categories", categories);
        result.put("searchParams", searchParams);

        // Debug information
        Map<String, Object> debugInfo = new HashMap<>();
        debugInfo.put("rawQuery", query);
        debugInfo.put("parsedKeyword", keywordToPass);
        debugInfo.put("parsedPrice", priceToPass);
        debugInfo.put("priceIsNull", priceToPass == null);
        debugInfo.put("productCount", products.size());
        result.put("debug", debugInfo);

        System.out.println("DEBUG ===== MAIN SEARCH END =====");
        return result;
    }

    /**
     * IMPROVED PARSING with a robust, regex-based approach.
     * This handles currency symbols and keywords ("under", "below", "less than")
     * more reliably and in a single step.
     */
    private SearchParams parseSearchQuery(String query) {
        System.out.println("PARSE ===== PARSING START (V4) =====");
        System.out.println("PARSE Input query: '" + query + "'");

        if (query == null || query.trim().isEmpty()) {
            System.out.println("PARSE Query is null or empty, returning null params");
            return new SearchParams(null, null, query);
        }

        String normalizedQuery = query.trim().toLowerCase();
        System.out.println("PARSE Normalized query: '" + normalizedQuery + "'");

        String keyword = null;
        Double price = null;

        // Pattern to match queries with price keywords
        // It captures the keyword part and the price part separately
        Pattern priceKeywordPattern = Pattern.compile("(.+)\\s+(?:under|below|less than)\\s*([$]?\\s*\\d+(?:\\.\\d+)?)\\b", Pattern.CASE_INSENSITIVE);
        Matcher priceKeywordMatcher = priceKeywordPattern.matcher(normalizedQuery);

        // Check if the query matches the price keyword pattern
        if (priceKeywordMatcher.matches()) {
            System.out.println("PARSE SUCCESS Found price keyword pattern.");
            keyword = priceKeywordMatcher.group(1).trim();
            String priceString = priceKeywordMatcher.group(2);
            System.out.println("PARSE Matched keyword part: '" + keyword + "'");
            System.out.println("PARSE Matched price part: '" + priceString + "'");

            try {
                // Remove all non-digit and non-decimal point characters before parsing
                String cleanedPriceString = priceString.replaceAll("[^\\d.]", "").trim();
                price = Double.parseDouble(cleanedPriceString);
                System.out.println("PARSE Successfully parsed price: " + price);
            } catch (NumberFormatException e) {
                System.out.println("PARSE FAILED to parse price from '" + priceString + "'. Keeping price as null.");
                keyword = query; // Fallback to original query as keyword
            }

        } else {
            System.out.println("PARSE No price keyword pattern found. Using entire query as keyword.");
            keyword = query.trim();
        }

        System.out.println("PARSE FINAL PARSING RESULT:");
        System.out.println("PARSE   - keyword: '" + keyword + "'");
        System.out.println("PARSE   - price: " + price);
        System.out.println("PARSE ===== PARSING END (V4) =====");

        return new SearchParams(keyword, price, query);
    }

    /**
     * DEBUG ENDPOINT: Test price filtering specifically
     */
    @GetMapping("/debug-price-filter")
    public Map<String, Object> debugPriceFilter(@RequestParam(required = false) Double maxPrice) {
        System.out.println("DEBUG-PRICE ===== PRICE FILTER DEBUG START =====");
        System.out.println("DEBUG-PRICE Input maxPrice: " + maxPrice);

        // Get all products from Elasticsearch
        List<ProductDocument> allProducts = StreamSupport.stream(
            productService.getAllElasticProducts().spliterator(), false)
            .collect(Collectors.toList());

        System.out.println("DEBUG-PRICE Total products in index: " + allProducts.size());

        // Show all products with their prices
        System.out.println("DEBUG-PRICE All products with prices:");
        List<Map<String, Object>> allProductsInfo = allProducts.stream().map(p -> {
            Map<String, Object> info = new HashMap<>();
            info.put("name", p.getProductName());
            info.put("price", p.getProductPrice());
            info.put("priceType", p.getProductPrice() != null ? p.getProductPrice().getClass().getSimpleName() : "null");

            boolean wouldMatch = maxPrice == null || (p.getProductPrice() != null && p.getProductPrice() <= maxPrice);
            info.put("wouldMatchFilter", wouldMatch);

            System.out.println("DEBUG-PRICE Product: " + p.getProductName() +
                " | Price: ₹" + p.getProductPrice() +
                " | Would match filter (≤" + maxPrice + "): " + wouldMatch);

            return info;
        }).collect(Collectors.toList());

        // Filter products manually to see what should match
        List<ProductDocument> filteredProducts = allProducts.stream()
            .filter(p -> maxPrice == null || (p.getProductPrice() != null && p.getProductPrice() <= maxPrice))
            .collect(Collectors.toList());

        System.out.println("DEBUG-PRICE Manually filtered count: " + filteredProducts.size());

        // Test the actual service method
        List<ProductDocument> serviceResult = productService.searchProducts(null, maxPrice);
        System.out.println("DEBUG-PRICE Service method returned: " + serviceResult.size());

        Map<String, Object> result = new HashMap<>();
        result.put("inputMaxPrice", maxPrice);
        result.put("totalProducts", allProducts.size());
        result.put("manuallyFilteredCount", filteredProducts.size());
        result.put("serviceMethodCount", serviceResult.size());
        result.put("allProducts", allProductsInfo);
        result.put("serviceResults", serviceResult.stream().map(p -> {
            Map<String, Object> info = new HashMap<>();
            info.put("name", p.getProductName());
            info.put("price", p.getProductPrice());
            return info;
        }).collect(Collectors.toList()));

        System.out.println("DEBUG-PRICE ===== PRICE FILTER DEBUG END =====");
        return result;
    }
    /**
     * PARSING TEST ENDPOINT
     */
    @GetMapping("/test-parsing-only")
    public Map<String, Object> testParsingOnly(@RequestParam("query") String query) {
        SearchParams params = parseSearchQuery(query);

        Map<String, Object> result = new HashMap<>();
        result.put("originalQuery", query);
        result.put("parsedKeyword", params.getKeyword());
        result.put("parsedPrice", params.getPriceFilter());
        result.put("parsingWorked", params.getPriceFilter() != null);

        return result;
    }

    /**
     * SYNC ENDPOINT
     */
    @PostMapping("/sync")
    public Map<String, Object> syncElasticsearch() {
        System.out.println("SYNC ===== ELASTICSEARCH SYNC TRIGGERED =====");
        productService.syncAllProductsToElasticsearch();

        Map<String, Object> result = new HashMap<>();
        result.put("message", "Elasticsearch sync completed successfully");
        result.put("timestamp", new Date());

        // Verify sync by getting count
        List<ProductDocument> allProducts = StreamSupport.stream(
            productService.getAllElasticProducts().spliterator(), false)
            .collect(Collectors.toList());

        result.put("totalProductsIndexed", allProducts.size());
        System.out.println("SYNC ===== SYNC COMPLETED, " + allProducts.size() + " products indexed =====");

        return result;
    }

    /**
     * DEBUG ELASTICSEARCH DATA
     */
    @GetMapping("/debug-elasticsearch")
    public Map<String, Object> debugElasticsearch() {
        productService.debugElasticsearchData();

        List<ProductDocument> allProducts = StreamSupport.stream(
            productService.getAllElasticProducts().spliterator(), false)
            .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("totalProducts", allProducts.size());
        result.put("sampleProducts", allProducts.stream().limit(10).map(p -> {
            Map<String, Object> info = new HashMap<>();
            info.put("id", p.getId());
            info.put("name", p.getProductName());
            info.put("price", p.getProductPrice());
            info.put("priceType", p.getProductPrice() != null ? p.getProductPrice().getClass().getSimpleName() : "null");
            info.put("category", p.getCategoryName());
            return info;
        }).collect(Collectors.toList()));

        return result;
    }
}
