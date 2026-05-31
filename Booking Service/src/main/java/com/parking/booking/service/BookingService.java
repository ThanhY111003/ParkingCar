package com.parking.booking.service;

import com.parking.booking.client.ParkingClient;
import com.parking.booking.dto.ParkingLotDto;
import com.parking.booking.dto.BookingResponseDto; // Nhớ tạo file này ở bước sau
import com.parking.booking.entity.Booking;
import com.parking.booking.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {

    @Autowired
    private ParkingClient parkingClient;

    @Autowired
    private BookingRepository bookingRepository;

    // ==========================================
    // 1. LUỒNG XE VÀO BÃI (CHECK-IN)
    // ==========================================
    public String processCheckIn(Long parkingLotId, String licensePlate) {
        try {
            ParkingLotDto lot = parkingClient.getParkingLotById(parkingLotId);
            if (lot == null) return "Lỗi: Bãi xe không tồn tại!";

            Booking newBooking = new Booking();
            newBooking.setLicensePlate(licensePlate);
            newBooking.setCheckInTime(LocalDateTime.now()); // Lưu giờ vào thực tế
            newBooking.setStatus("INSIDE");                 // Trạng thái: Đang trong bãi

            // Sinh mã vé (đóng vai trò là mã thẻ xe giao cho khách)
            long generatedOrderCode = System.currentTimeMillis() % 1000000000L;
            newBooking.setOrderCode(generatedOrderCode);

            bookingRepository.save(newBooking);

            return "CHECK-IN THÀNH CÔNG! Mã vé: " + generatedOrderCode + " | Xe: " + licensePlate;

        } catch (Exception e) {
            e.printStackTrace();
            return "Lỗi hệ thống khi Check-in: " + e.getMessage();
        }
    }

    // ==========================================
    // 2. LUỒNG XE RA BÃI (CHECK-OUT & TÍNH TIỀN)
    // ==========================================
    public BookingResponseDto processCheckOut(long cardId, String exitPlate) {
        // Tìm vé trong DB theo mã thẻ bảo vệ nhập
        Optional<Booking> bookingOptional = bookingRepository.findByOrderCode(cardId);

        if (bookingOptional.isEmpty()) {
            throw new RuntimeException("Lỗi: Mã vé không tồn tại trên hệ thống!");
        }

        Booking ticket = bookingOptional.get();

        if (!"INSIDE".equals(ticket.getStatus())) {
            throw new RuntimeException("Lỗi: Xe này không nằm trong bãi hoặc vé đã được xử lý!");
        }

        // XÁC THỰC CHÉO: So sánh biển số AI đọc lúc ra với biển số lưu lúc vào
        if (!ticket.getLicensePlate().equalsIgnoreCase(exitPlate)) {
            throw new RuntimeException("CẢNH BÁO BẢO MẬT: Biển số ra (" + exitPlate + ") KHÔNG KHỚP biển số vào (" + ticket.getLicensePlate() + ")!");
        }

        // CHỐT THỜI GIAN VÀ TÍNH TIỀN
        LocalDateTime now = LocalDateTime.now();
        ticket.setCheckOutTime(now);

        // Tính số phút đỗ xe
        long minutes = Duration.between(ticket.getCheckInTime(), now).toMinutes();
        if (minutes == 0) minutes = 1; // Tối thiểu 1 phút

        // Công thức tính: 15 phút = 1 block (5000đ)
        long totalPrice = ((minutes / 15) + 1) * 5000L;
        ticket.setTotalPrice(totalPrice);

        ticket.setStatus("PAYING"); // Chờ thu tiền

        bookingRepository.save(ticket); // Cập nhật xuống DB

        // Đóng gói dữ liệu trả về cho Frontend hiển thị
        BookingResponseDto response = new BookingResponseDto();
        response.setOrderCode(ticket.getOrderCode());
        response.setLicensePlate(ticket.getLicensePlate());
        response.setCheckInTime(ticket.getCheckInTime());
        response.setCheckOutTime(now);
        response.setDurationMinutes(minutes);
        response.setTotalPrice(totalPrice);
        response.setMessage("Xác thực an toàn. Vui lòng thu tiền!");

        return response;
    }

    // ==========================================
    // 3. CẬP NHẬT TRẠNG THÁI VÀ LẤY DANH SÁCH
    // ==========================================
    public void updatePaymentStatus(long orderCode, String status) {
        Optional<Booking> bookingOptional = bookingRepository.findByOrderCode(orderCode);
        if (bookingOptional.isPresent()) {
            Booking booking = bookingOptional.get();
            booking.setStatus(status); // Sẽ đổi thành "COMPLETED" khi thanh toán xong
            bookingRepository.save(booking);
        }
    }

    public List<Booking> getPendingAndPaidBookings() {
        // Cập nhật lại các trạng thái cần lấy lên màn hình bảo vệ
        return bookingRepository.findByStatusIn(List.of("INSIDE", "PAYING", "COMPLETED"));
    }
}