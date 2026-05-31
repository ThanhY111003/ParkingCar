package com.parking.booking.dto;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BookingResponseDto {
    private long orderCode;
    private String licensePlate;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private long durationMinutes;
    private long totalPrice;
    private String message;


}