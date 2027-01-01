package com.smartgrocery.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartgrocery.model.CartItem;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import org.springframework.core.io.ClassPathResource;
import java.util.ArrayList;
import java.util.List;

@Repository
public class CartRepository {

    private static final Logger logger = LogManager.getLogger(CartRepository.class);

    private final ObjectMapper objectMapper;
    private final ClassPathResource resource =
        new ClassPathResource("data/cart.json");

    public CartRepository(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<CartItem> findAll() {
        try {
            if (Files.notExists(resource.getFile().toPath())) {
                return new ArrayList<>();
            }

            return new ArrayList<>(
                    objectMapper.readValue(
                            resource.getInputStream(),
                            new TypeReference<List<CartItem>>() {
                            }));

        } catch (IOException e) {
            logger.error("Error reading cart.json", e);
            throw new UncheckedIOException(e);
        }
    }

    public void saveAll(List<CartItem> items) {
        try {
            Files.createDirectories(
                    resource.getFile().toPath().getParent());

            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(resource.getFile(), items);

            logger.info("Cart saved successfully");

        } catch (IOException e) {
            logger.error("Error saving cart.json", e);
            throw new UncheckedIOException(e);
        }
    }
}