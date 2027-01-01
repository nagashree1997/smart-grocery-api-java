package com.smartgrocery.service.impl;

import com.smartgrocery.dto.*;
import com.smartgrocery.model.*;
import com.smartgrocery.repository.CartRepository;
import com.smartgrocery.service.*;
import org.apache.logging.log4j.*;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.*;

@Service
public class CartServiceImpl implements CartService {
    private static final Logger log = LogManager.getLogger(CartServiceImpl.class);
    private final CartRepository repository;
    private final ProductService products;

    public CartServiceImpl(CartRepository repository, ProductService products) {
        this.repository = repository;
        this.products = products;
    }

    @Override
    public synchronized CartResponse get() {
        return response(repository.findAll());
    }

    @Override
    public synchronized CartResponse add(AddCartRequest request) {
        if (request == null || request.productId() == null || request.quantity() == null || request.productId() <= 0
                || request.quantity() <= 0)
            throw new IllegalArgumentException("productId and quantity must be positive");
        Product p = products.require(request.productId());
        List<CartItem> items = repository.findAll();
        long existing = items.stream().filter(i -> i.productId().equals(p.id())).mapToLong(i -> i.quantity()).sum();
        long requested = existing + request.quantity();
        if (requested > p.stock()) {
            log.warn("Insufficient stock productId={} requested={} stock={}", p.id(), requested, p.stock());
            throw new IllegalArgumentException("Requested quantity exceeds available stock");
        }
        items.removeIf(i -> i.productId().equals(p.id()));
        items.add(new CartItem(p.id(), (int) requested));
        repository.saveAll(items);
        log.info("Added productId={} quantity={}", p.id(), request.quantity());
        return response(items);
    }

    @Override
    public synchronized CartResponse remove(Long id) {
        List<CartItem> items = repository.findAll();
        if (!items.removeIf(i -> i.productId().equals(id))) {
            log.warn("Cart item not found: {}", id);
            throw new NoSuchElementException("Cart item not found: " + id);
        }
        repository.saveAll(items);
        log.info("Removed productId={}", id);
        return response(items);
    }

    private CartResponse response(List<CartItem> items) {
        List<CartLine> lines = items.stream().map(i -> {
            Product p = products.require(i.productId());
            return new CartLine(p.id(), p.name(), i.quantity(), p.price(),
                    p.price().multiply(BigDecimal.valueOf(i.quantity())));
        }).toList();
        BigDecimal total = lines.stream().map(CartLine::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(lines, total);
    }
}
