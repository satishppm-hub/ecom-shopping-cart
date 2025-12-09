package com.ecom.controller;

import com.ecom.dto.CartDTO;
import com.ecom.dto.CartItemDTO;
import com.ecom.model.Cart;
import com.ecom.service.CartService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CartController.class)
class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CartService cartService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetCartItems() throws Exception {
    	
    	
        CartDTO.Item item = new CartDTO.Item(1L, 100);
        
        CartDTO cart = new CartDTO();
    	cart.setId(1L);
    	cart.setItems(List.of(item));

        when(cartService.getCart(1L)).thenReturn(cart);

        mockMvc.perform(get("/api/cart/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productId").value(1L))
                .andExpect(jsonPath("$[0].quantity").value(100));

        verify(cartService, times(1)).getCart(1L);
    }

    @Test
    void testAddToCart() throws Exception {
        CartDTO.Item item = new CartDTO.Item(10L, 100);

        Cart cart = new Cart();
        CartDTO cartDTO = new CartDTO();
        cartDTO.setId(1L);
        cartDTO.setItems(List.of(item));

        when(cartService.addItem(any(Long.class), any(CartItemDTO.class))).thenReturn(cart);
        when(cartService.getCart(any(Long.class))).thenReturn(cartDTO);

        mockMvc.perform(post("/api/cart/1/items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(item)))
                .andExpect(status().isOk())
                .andDo(handler -> handler.getAsyncResult())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.items[0].itemId").value(1))
                .andExpect(jsonPath("$.items[0].productId").value(1))
                .andExpect(jsonPath("$.items[0].productName").value("Wireless Mouse"))
                .andExpect(jsonPath("$.items[0].quantity").value(5))
                .andExpect(jsonPath("$.items[0].price").value(19.99));

        verify(cartService, times(1)).addItem(any(Long.class), any(CartItemDTO.class));
    }

    @Test
    void testRemoveItemFromCart() throws Exception {
    	long cartId = 1L;
        long itemId = 5L;

        doNothing().when(cartService).removeItem(cartId, itemId);

        mockMvc.perform(delete("/api/cart/{itemId}", itemId))
                .andExpect(status().isOk());

        verify(cartService, times(1)).removeItem(cartId, itemId);
    }
}
