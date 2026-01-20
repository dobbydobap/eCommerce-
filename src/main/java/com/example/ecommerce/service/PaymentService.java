package com.example.ecommerce.service;

import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderService orderService;

    public Payment createPayment(String orderId) {
        Order order = orderService.getOrderById(orderId);

        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setAmount(order.getTotalAmount());
        payment.setStatus("PENDING");
        payment.setPaymentId(UUID.randomUUID().toString());
        payment.setCreatedAt(LocalDateTime.now());

        return paymentRepository.save(payment);
    }

    public Payment handleWebhook(String orderId, String paymentId, String status) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found for order: " + orderId));

        payment.setPaymentId(paymentId);
        payment.setStatus(status);
        paymentRepository.save(payment);

        // Update order status based on payment status
        if ("SUCCESS".equals(status)) {
            orderService.updateOrderStatus(orderId, "PAID");
        } else if ("FAILED".equals(status)) {
            orderService.updateOrderStatus(orderId, "FAILED");
        }

        return payment;
    }
}
