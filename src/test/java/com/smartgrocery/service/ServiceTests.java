package com.smartgrocery.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.smartgrocery.dto.AddCartRequest;
import com.smartgrocery.model.CartItem;
import com.smartgrocery.model.Product;
import com.smartgrocery.repository.CartRepository;
import com.smartgrocery.repository.ProductRepository;
import com.smartgrocery.service.impl.CartServiceImpl;
import com.smartgrocery.service.impl.ProductServiceImpl;

class ServiceTests {
    @Test
    void productFiltering() {
        ProductRepository repo = mock(ProductRepository.class);
        when(repo.findAll()).thenReturn(List.of(new Product(1L, "Milk", "Dairy", new BigDecimal("60"), 3)));
        ProductService service = new ProductServiceImpl(repo);
        assertEquals(1, service.search("mil", "dairy").size());
        assertTrue(service.search("apple", null).isEmpty());
    }

    @Test
    void cartTotalUpdatesAfterRemoval() {
        CartRepository cart = mock(CartRepository.class);
        ProductService products = mock(ProductService.class);
        when(products.require(1L)).thenReturn(new Product(1L, "Milk", "Dairy", new BigDecimal("60"), 3));
        when(cart.findAll()).thenAnswer(invocation -> new ArrayList<>(List.of(new CartItem(1L, 2))));
        CartService service = new CartServiceImpl(cart, products);
        assertEquals(0, new BigDecimal("120").compareTo(service.get().total()));
        assertEquals(0, BigDecimal.ZERO.compareTo(service.remove(1L).total()));
        verify(cart).saveAll(argThat(items -> items != null && items.isEmpty()));
    }

    @Test
    void rejectsOverstock() {
        CartRepository cart = mock(CartRepository.class);
        ProductService products = mock(ProductService.class);
        when(products.require(1L)).thenReturn(new Product(1L, "Milk", "Dairy", new BigDecimal("60"), 3));
        when(cart.findAll()).thenReturn(new ArrayList<>());
        CartService service = new CartServiceImpl(cart, products);
        assertThrows(IllegalArgumentException.class, () -> service.add(new AddCartRequest(1L, 4)));
        verify(cart, never()).saveAll(anyList());
    }
}
