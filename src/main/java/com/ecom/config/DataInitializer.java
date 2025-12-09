package com.ecom.config;

import com.ecom.model.Cart;
import com.ecom.model.Product;
import com.ecom.repository.CartRepository;
import com.ecom.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner loadData(ProductRepository productRepository, CartRepository cartRepository) {
        return args -> {
            productRepository.save(new Product("Wireless Mouse", "WM-100", new BigDecimal("19.99")));
            productRepository.save(new Product("Mechanical Keyboard", "MK-200", new BigDecimal("59.99")));
            productRepository.save(new Product("USB-C Cable", "UC-300", new BigDecimal("9.99")));
            
            cartRepository.save(new Cart());
        };
    }
}
