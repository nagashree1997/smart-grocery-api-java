package com.smartgrocery.service.impl;

import com.smartgrocery.model.Product;
import com.smartgrocery.repository.ProductRepository;
import com.smartgrocery.service.ProductService;
import org.apache.logging.log4j.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ProductServiceImpl implements ProductService {
    private static final Logger log = LogManager.getLogger(ProductServiceImpl.class);
    private final ProductRepository repository;

    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Product> search(String search, String category) {
        log.debug("Filtering products search={} category={}", search, category);
        List<Product> result = repository.findAll().stream()
                .filter(p -> search == null
                        || p.name().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT)))
                .filter(p -> category == null || p.category().equalsIgnoreCase(category)).toList();
        log.info("Returning {} products", result.size());
        return result;
    }

    @Override
    public Product require(Long id) {

        return repository.findById(id).orElseThrow(() -> {
            log.warn("Product not found: {}", id);
            return new NoSuchElementException("Product not found: " + id);
        });

    }

}