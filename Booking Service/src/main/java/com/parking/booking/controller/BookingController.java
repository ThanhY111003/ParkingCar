package com.parking.booking.controller;

import com.parking.booking.dto.BookingRequest;
import com.parking.booking.dto.BookingResponseDto; // <--- Cần import DTO trả về cho lối ra
import com.parking.booking.entity.Booking;
import com.parking.booking.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    // ==========================================
    // 1. API LÚC XE VÀO (Camera AI Python sẽ gọi cái này)
    // ==========================================
    @PostMapping("/{parkingLotId}")
    public ResponseEntity<String> checkIn(
            @PathVariable Long parkingLotId,
            @RequestBody BookingRequest request) {

        // Gọi hàm Check-in thay vì hàm cũ
        String result = bookingService.processCheckIn(parkingLotId, request.getLicensePlate());
        return ResponseEntity.ok(result);
    }

    // ==========================================
    // 2. API LÚC XE RA (Giao diện ReactJS của bảo vệ sẽ gọi cái này)
    // ==========================================
    @PostMapping("/checkout")
    public ResponseEntity<?> checkOut(
            @RequestParam("cardId") long cardId,
            @RequestParam("exitPlate") String exitPlate) {
        try {
            // Ném thẻ xe và biển số AI đọc được xuống Service để xác thực chéo
            BookingResponseDto result = bookingService.processCheckOut(cardId, exitPlate);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            // Nếu biển số không khớp hoặc sai mã thẻ, trả về lỗi đỏ chót (HTTP 400)
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ==========================================
    // 3. API CẬP NHẬT TRẠNG THÁI (Sau khi thu tiền xong)
    // ==========================================
    @PutMapping("/{orderCode}/status")
    public ResponseEntity<String> updateStatus(
            @PathVariable("orderCode") long orderCode,
            @RequestParam("status") String status) {
        try {
            bookingService.updatePaymentStatus(orderCode, status);
            return ResponseEntity.ok("Cập nhật trạng thái thành công");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lỗi cập nhật: " + e.getMessage());
        }
    }

    // ==========================================
    // 4. LẤY DANH SÁCH LÊN MÀN HÌNH BẢO VỆ
    // ==========================================
    @GetMapping("/pending-and-paid")
    public ResponseEntity<List<Booking>> getActiveBookings() {
        return ResponseEntity.ok(bookingService.getPendingAndPaidBookings());
    }
}