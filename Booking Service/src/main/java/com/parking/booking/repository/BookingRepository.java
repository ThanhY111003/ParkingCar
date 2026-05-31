package com.parking.booking.repository;

import com.parking.booking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    // Tìm đơn hàng bằng mã orderCode do PayOS trả về
    Optional<Booking> findByOrderCode(Long orderCode);

    List<Booking> findByStatusIn(List<String> statuses);
}