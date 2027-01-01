package com.smartgrocery.service;

import com.smartgrocery.model.Product;
import java.util.List;

public interface ProductService {
    List<Product> search(String search, String category);

    Product require(Long id);
}
