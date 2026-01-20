package com.example.ecommerce.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.ecommerce.dto.AddToCartRequest;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.ProductRepository;

@Service
public class CartService {
    @Autowired private CartRepository cartRepository;
    @Autowired private ProductRepository productRepository;

    public CartItem addToCart(AddToCartRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getStock() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock available");
        }

        Optional<CartItem> existing = cartRepository.findByUserIdAndProductId(request.getUserId(), request.getProductId());
        CartItem item;

        if (existing.isPresent()) {
            item = existing.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
        } else {
            item = new CartItem(request.getUserId(), request.getProductId(), request.getQuantity());
        }
        
        return cartRepository.save(item);
    }

    public List<CartItem> getCart(String userId) {
        List<CartItem> items = cartRepository.findByUserId(userId);
        // Enrich items with Product details for the frontend
        items.forEach(item -> 
            productRepository.findById(item.getProductId()).ifPresent(item::setProduct)
        );
        return items;
    }

    public void clearCart(String userId) {
        cartRepository.deleteByUserId(userId);
    }
}