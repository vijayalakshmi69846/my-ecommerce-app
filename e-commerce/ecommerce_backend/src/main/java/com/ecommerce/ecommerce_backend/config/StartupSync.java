package com.ecommerce.ecommerce_backend.config;

import com.ecommerce.ecommerce_backend.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.boot.context.event.ApplicationReadyEvent;

@Component
public class StartupSync {

    @Autowired
    private ProductService productService;

    @EventListener(ApplicationReadyEvent.class)
    public void syncOnStartup() {
        productService.syncAllProductsToElasticsearch();
        System.out.println("✅ Synced DB → Elasticsearch on startup.");
    }
}
