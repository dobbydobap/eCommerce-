package com.example.ecommerce.webhook;

import com.example.ecommerce.dto.PaymentWebhookRequest;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
public class PaymentWebhookController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/payment")
    public ResponseEntity<Payment> handlePaymentWebhook(@RequestBody PaymentWebhookRequest request) {
        Payment payment = paymentService.handleWebhook(
                request.getOrderId(),
                request.getPaymentId(),
                request.getStatus());
        return ResponseEntity.ok(payment);
    }
}
