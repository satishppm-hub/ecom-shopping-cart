package com.ecom.service;

import com.ecom.dto.CartDTO;
import com.ecom.dto.CartItemDTO;
import com.ecom.exception.NotFoundException;
import com.ecom.model.Cart;
import com.ecom.model.CartItem;
import com.ecom.model.Product;
import com.ecom.repository.CartItemRepository;
import com.ecom.repository.CartRepository;
import com.ecom.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;

    public CartService(CartRepository cartRepository, ProductRepository productRepository, CartItemRepository cartItemRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.cartItemRepository = cartItemRepository;
    }

    @Transactional
    public Cart addItem(Long cartId, CartItemDTO dto) {
        Cart cart = cartRepository.findById(cartId).orElseGet(Cart::new);

        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new NotFoundException("Product not found with id " + dto.getProductId()));

        List<CartItem> existing = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(product.getId())).collect(Collectors.toList());

        if (!existing.isEmpty()) {
            CartItem item = existing.get(0);
            item.setQuantity(item.getQuantity() + dto.getQuantity());
        } else {
            CartItem newItem = new CartItem(product, dto.getQuantity());
            cart.addItem(newItem);
        }

        return cartRepository.save(cart);
    }

    @Transactional
    public Cart updateItemQuantity(Long cartId, Long itemId, int quantity) {
        Cart cart = cartRepository.findById(cartId).orElseThrow(() -> new NotFoundException("Cart not found"));
        CartItem item = cart.getItems().stream().filter(i -> i.getId().equals(itemId)).findFirst()
                .orElseThrow(() -> new NotFoundException("Cart item not found"));

        if (quantity <= 0) {
            cart.removeItem(item);
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(quantity);
        }

        return cartRepository.save(cart);
    }

    @Transactional
    public void removeItem(Long cartId, Long itemId) {
        Cart cart = cartRepository.findById(cartId).orElseThrow(() -> new NotFoundException("Cart not found"));
        CartItem item = cart.getItems().stream().filter(i -> i.getId().equals(itemId)).findFirst()
                .orElseThrow(() -> new NotFoundException("Cart item not found"));
        cart.removeItem(item);
        cartRepository.save(cart);
        cartItemRepository.delete(item);
    }

    @Transactional(readOnly = true)
    public CartDTO getCart(Long cartId) {
        Cart cart = cartRepository.findById(cartId).orElseThrow(() -> new NotFoundException("Cart not found"));

        CartDTO dto = new CartDTO();
        dto.setId(cart.getId());
        List<CartDTO.Item> items = cart.getItems().stream().map(i -> {
            CartDTO.Item m = new CartDTO.Item();
            m.itemId = i.getId();
            m.productId = i.getProduct().getId();
            m.productName = i.getProduct().getName();
            m.quantity = i.getQuantity();
            m.price = i.getProduct().getPrice();
            return m;
        }).collect(Collectors.toList());
        dto.setItems(items);
        return dto;
    }
}
