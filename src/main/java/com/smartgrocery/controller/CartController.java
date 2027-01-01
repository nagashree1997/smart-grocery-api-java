package com.smartgrocery.controller;

import com.smartgrocery.dto.*;
import com.smartgrocery.service.CartService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("smart-grocery/api/cart")
public class CartController {
    private final CartService service;

    public CartController(CartService service) {
        this.service = service;
    }

    @GetMapping
    public CartResponse get() {
        return service.get();
    }

    @PostMapping
    public CartResponse add(@Valid @RequestBody AddCartRequest request) {
        return service.add(request);
    }

    @DeleteMapping("/{id}")
    public CartResponse remove(@PathVariable Long id) {
        return service.remove(id);
    }
}
