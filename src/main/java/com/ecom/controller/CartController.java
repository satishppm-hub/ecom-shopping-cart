package com.ecom.controller;

import com.ecom.dto.CartDTO;
import com.ecom.dto.CartItemDTO;
import com.ecom.model.Cart;
import com.ecom.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // Create or add item to cart
    @PostMapping("/{cartId}/items")
    public ResponseEntity<CartDTO> addItem(@PathVariable Long cartId, @Valid @RequestBody CartItemDTO dto) {
        Cart c = cartService.addItem(cartId, dto);
        return ResponseEntity.ok(cartService.getCart(c.getId()));
    }

    // Update quantity of an item
    @PutMapping("/{cartId}/items/{itemId}")
    public ResponseEntity<CartDTO> updateItem(@PathVariable Long cartId, @PathVariable Long itemId, @RequestBody CartItemDTO dto) {
        Cart c = cartService.updateItemQuantity(cartId, itemId, dto.getQuantity());
        return ResponseEntity.ok(cartService.getCart(c.getId()));
    }

    // Remove item
    @DeleteMapping("/{cartId}/items/{itemId}")
    public ResponseEntity<Void> removeItem(@PathVariable Long cartId, @PathVariable Long itemId) {
        cartService.removeItem(cartId, itemId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{cartId}")
    public ResponseEntity<CartDTO> getCart(@PathVariable Long cartId) {
        return ResponseEntity.ok(cartService.getCart(cartId));
    }
}
