package com.smartgrocery.controller;

import com.smartgrocery.model.Product;
import com.smartgrocery.service.ProductService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("smart-grocery/api/products")
public class ProductController {
    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    public List<Product> list(@RequestParam(required = false) String search,
            @RequestParam(required = false) String category) {
        return service.search(search, category);
    }
}
