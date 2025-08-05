package com.ecommerce.ecommerce_backend.elasticsearch;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

/**
 * A Spring Data Elasticsearch repository for ProductDocument.
 * Provides basic CRUD operations and custom query methods.
 */
public interface ProductSearchRepository extends ElasticsearchRepository<ProductDocument, String> {
}
