package com.example.ecommerce.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.OrderItem;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.ProductRepository;

@Service
public class OrderService {
    @Autowired private OrderRepository orderRepository;
    @Autowired private CartRepository cartRepository;
    @Autowired private ProductRepository productRepository;

    public Order createOrder(String userId) {
        List<CartItem> cartItems = cartRepository.findByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        double finalAmount = 0.0;
        List<OrderItem> orderItems = new ArrayList<>();

        // Process each item: Check stock, deduct stock, calculate price
        for (CartItem ci : cartItems) {
            Product p = productRepository.findById(ci.getProductId()).orElseThrow();
            
            if (p.getStock() < ci.getQuantity()) {
                throw new RuntimeException("Product " + p.getName() + " is out of stock");
            }

            p.setStock(p.getStock() - ci.getQuantity());
            productRepository.save(p);

            finalAmount += p.getPrice() * ci.getQuantity();
            orderItems.add(new OrderItem(ci.getProductId(), ci.getQuantity(), p.getPrice()));
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setTotalAmount(finalAmount);
        order.setStatus("CREATED");
        order.setCreatedAt(Instant.now());
        order.setItems(orderItems);

        // Save order and clear cart
        Order savedOrder = orderRepository.save(order);
        cartRepository.deleteByUserId(userId);
        
        return savedOrder;
    }

    public Order getOrder(String orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }
}