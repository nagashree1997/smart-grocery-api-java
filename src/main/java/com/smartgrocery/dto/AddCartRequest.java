package com.smartgrocery.dto;

import jakarta.validation.constraints.*;

public record AddCartRequest(@NotNull @Positive Long productId, @NotNull @Positive Integer quantity) {
}
