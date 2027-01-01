package com.smartgrocery.service;

import com.smartgrocery.dto.*;

public interface CartService {
    CartResponse get();

    CartResponse add(AddCartRequest request);

    CartResponse remove(Long productId);
}
