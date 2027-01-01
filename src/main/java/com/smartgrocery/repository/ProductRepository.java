package com.smartgrocery.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartgrocery.model.Product;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import org.springframework.core.io.ClassPathResource;
import java.util.List;
import java.util.Optional;

@Repository
public class ProductRepository {

    private static final Logger logger = LogManager.getLogger(ProductRepository.class);

    private final ObjectMapper objectMapper;
    private final ClassPathResource resource =
        new ClassPathResource("data/products.json");

    public ProductRepository(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<Product> findAll() {
        try {
            return objectMapper.readValue(
                    resource.getInputStream(),
                    new TypeReference<List<Product>>() {
                    });
        } catch (IOException e) {
            logger.error("Error reading products.json", e);
            throw new UncheckedIOException(e);
        }
    }

    public Optional<Product> findById(Long id) {
        return findAll().stream()
                .filter(product -> product.id().equals(id))
                .findFirst();
    }
}