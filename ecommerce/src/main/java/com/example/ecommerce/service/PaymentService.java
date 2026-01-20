package com.example.ecommerce.service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.ecommerce.dto.PaymentRequest;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.PaymentRepository;

@Service
public class PaymentService {
    @Autowired private PaymentRepository paymentRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private RestTemplate restTemplate;

    public Payment initiatePayment(PaymentRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setStatus("PENDING");
        payment.setPaymentId("pay_mock_" + UUID.randomUUID().toString().substring(0, 8));
        payment.setCreatedAt(Instant.now());

        Payment savedPayment = paymentRepository.save(payment);

        // Run the Mock Provider Logic asynchronously
        CompletableFuture.runAsync(() -> processMockPayment(order.getId(), savedPayment.getPaymentId()));

        return savedPayment;
    }

    private void processMockPayment(String orderId, String paymentId) {
        try {
            System.out.println("Mock Payment Provider: Processing payment for " + orderId);
            Thread.sleep(3000); // Simulate 3s delay

            // Call our own webhook
            String webhookUrl = "http://localhost:8080/api/webhooks/payment";
            Map<String, Object> payload = Map.of(
                    "orderId", orderId,
                    "paymentId", paymentId,
                    "status", "SUCCESS"
            );

            restTemplate.postForEntity(webhookUrl, payload, String.class);
            System.out.println("Mock Payment Provider: Webhook sent successfully!");

        } catch (Exception e) {
            // This printStackTrace is fine here!
            e.printStackTrace();
        }
    }

    public void handleWebhook(String orderId, String status) {
        if ("SUCCESS".equals(status)) {
            Order order = orderRepository.findById(orderId).orElse(null);
            if (order != null) {
                order.setStatus("PAID");
                orderRepository.save(order);
            }
            Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);
            if (payment != null) {
                payment.setStatus("SUCCESS");
                paymentRepository.save(payment);
            }
        }
    }
}