package com.smartgrocery.dto;

import java.math.BigDecimal;

public record CartLine(Long productId, String name, int quantity, BigDecimal price, BigDecimal subtotal) {
}
