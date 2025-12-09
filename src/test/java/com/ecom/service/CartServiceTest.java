package com.ecom.service;

import com.ecom.dto.CartDTO;
import com.ecom.dto.CartItemDTO;
import com.ecom.model.Cart;
import com.ecom.model.CartItem;
import com.ecom.repository.CartRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @InjectMocks
    private CartService cartService;

    @Test
    void testAddToCart() {
    	Cart cart = new Cart();
        CartItemDTO item = new CartItemDTO(1L, 10);
        when(cartRepository.save(cart)).thenReturn(cart);

        Cart result = cartService.addItem(1L, item);

        assertNotNull(result);
        verify(cartRepository, times(1)).save(cart);
    }

    @Test
    void testGetCartItems() {
    	Cart cart = new Cart();
    	cart.addItem(new CartItem());
        when(cartRepository.findAll()).thenReturn(List.of(cart));

        CartDTO result = cartService.getCart(1L);

        assertEquals(1, result.getItems().size());
        verify(cartRepository, times(1)).findAll();
    }
}
