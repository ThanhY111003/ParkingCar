package com.parking.payment.controller;

import com.parking.payment.dto.OrderRequest;
import com.parking.payment.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/create-payment")
    public ResponseEntity<String> createPayment(@RequestBody OrderRequest request) {
        try {
            String checkoutUrl = paymentService.createPayment(request);
            return ResponseEntity.ok(checkoutUrl);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Lỗi tạo thanh toán: " + e.getMessage());
        }
    }

    // Dùng Map tiêu chuẩn của Java để hứng dữ liệu an toàn tuyệt đối
    @PostMapping("/webhook")
    public ResponseEntity<Map<String, Object>> receiveWebhook(@RequestBody Map<String, Object> webhookBody) {
        try {
            paymentService.processWebhook(webhookBody);
            return ResponseEntity.ok(Map.of(
                    "error", 0,
                    "message", "Webhook received successfully"
            ));
        } catch (Exception e) {
            e.printStackTrace();
            // Xử lý chống lỗi null message
            String errorMessage = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            return ResponseEntity.status(500).body(Map.of(
                    "error", -1,
                    "message", errorMessage
            ));
        }
    }
}