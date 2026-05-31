package com.parking.booking.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Data
public class Booking {

    private LocalDateTime checkInTime;  // Thời gian xe vào
    private LocalDateTime checkOutTime; // Thời gian xe ra
    private Long pricePerHour = 10000L; // Giả sử đơn giá: 10.000đ / giờ

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Khóa chính tự tăng trong database

    // ==========================================
    // Nhóm 1: Liên kết thanh toán (Cực kỳ quan trọng)
    // ==========================================

    @Column(name = "order_code", unique = true)
    private Long orderCode; // Mã đơn hàng gửi sang PayOS (VD: 1717171717)

    @Column(name = "status")
    private String status;  // Trạng thái: "PENDING" (chờ thanh toán), "PAID" (đã trả tiền), "CANCELLED" (hủy)

    @Column(name = "total_price")
    private Long totalPrice; // Tổng tiền vé (Phải khớp với số tiền gửi sang PayOS)

    // ==========================================
    // Nhóm 2: Thông tin cốt lõi của bãi xe
    // ==========================================

    @Column(name = "parking_lot_id")
    private Long parkingLotId; // Lưu ID của bãi đỗ (Để biết xe này đỗ ở bãi nào bên PARKING-SERVICE)

    @Column(name = "license_plate", nullable = false)
    private String licensePlate; // Biển số xe của khách

    @Column(name = "customer_name")
    private String customerName; // Tên khách hàng (hoặc ID khách hàng nếu bạn có Service User riêng)

    // ==========================================
    // Nhóm 3: Quản lý thời gian
    // ==========================================

    @Column(name = "start_time")
    private LocalDateTime startTime; // Giờ xe bắt đầu vào bãi (Mở barie vào)

    @Column(name = "end_time")
    private LocalDateTime endTime;   // Giờ xe dự kiến ra khỏi bãi
}