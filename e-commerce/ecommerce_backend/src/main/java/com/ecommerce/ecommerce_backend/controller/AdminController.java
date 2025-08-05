package com.ecommerce.ecommerce_backend.controller;

import com.ecommerce.ecommerce_backend.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private ProductService productService;

    // Endpoint to manually sync products from DB to Elasticsearch
    @PostMapping("/sync-es")
    public ResponseEntity<String> syncToES() {
        productService.syncAllProductsToElasticsearch();
        return ResponseEntity.ok("✅ All products synced to Elasticsearch.");
    }
}
