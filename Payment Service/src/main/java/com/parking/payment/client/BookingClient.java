package com.parking.payment.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

// Tên "BOOKING-SERVICE" phải khớp y hệt với tên hiển thị trên trang Eureka
@FeignClient(name = "BOOKING-SERVICE")
public interface BookingClient {

    // Giả sử bên Booking Service bạn sẽ viết một API để cập nhật trạng thái đơn hàng như sau:
    @PutMapping("/api/v1/bookings/{orderCode}/status")
    ResponseEntity<String> updatePaymentStatus(
            @PathVariable("orderCode") long orderCode,
            @RequestParam("status") String status
    );
}