package com.parking.booking.client;

import com.parking.booking.dto.ParkingLotDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Tên phải khớp 100% với tên trong Eureka (viết hoa)
@FeignClient(name = "PARKING-SERVICE")
public interface ParkingClient {

    @GetMapping("/api/v1/parking-lots/{id}")
    ParkingLotDto getParkingLotById(@PathVariable("id") Long id);
}