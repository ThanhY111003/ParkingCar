package com.parking.payment.service;

import com.parking.payment.client.BookingClient; // Import client vừa tạo
import com.parking.payment.dto.OrderRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.payos.PayOS;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkRequest;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;
import java.util.Map;

@Service
public class PaymentService {

    @Autowired
    private PayOS payOS;

    @Autowired
    private BookingClient bookingClient; // Gọi nhân viên tổng đài vào đây

    public String createPayment(OrderRequest request) throws Exception {
        // ... (Code tạo payment giữ nguyên như cũ) ...
        CreatePaymentLinkRequest paymentRequest = CreatePaymentLinkRequest.builder()
                .orderCode(System.currentTimeMillis())
                .amount((long) request.getPrice())
                .description("Thanh toan ve xe")
                .cancelUrl("http://localhost:8080/cancel")
                .returnUrl("http://localhost:8080/success")
                .build();

        CreatePaymentLinkResponse response = payOS.paymentRequests().create(paymentRequest);
        return response.getCheckoutUrl();
    }

    public void processWebhook(Map<String, Object> webhookBody) throws Exception {

        Map<String, Object> data = (Map<String, Object>) webhookBody.get("data");
        if (data == null) {
            throw new Exception("Dữ liệu không đúng chuẩn, thiếu trường 'data'");
        }

        long orderCode = Long.parseLong(data.get("orderCode").toString());
        long amount = Long.parseLong(data.get("amount").toString());
        String description = data.get("description").toString();

        System.out.println("====== NHẬN THÔNG BÁO TỪ PAYOS ======");
        System.out.println("Mã đơn hàng: " + orderCode);
        System.out.println("Tiền vào: " + amount);

        // KẾT NỐI: Gọi sang BOOKING-SERVICE để cập nhật trạng thái đơn hàng thành "PAID" (Đã thanh toán)
        try {
            bookingClient.updatePaymentStatus(orderCode, "PAID");
            System.out.println("=> Đã gọi sang BOOKING-SERVICE mở barie thành công!");
        } catch (Exception e) {
            System.err.println("=> Lỗi khi gọi BOOKING-SERVICE: " + e.getMessage());
        }

        System.out.println("=====================================");
    }
}