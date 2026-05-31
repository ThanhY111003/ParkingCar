package com.parking.parkingservice.controller;

import com.parking.parkingservice.entity.ParkingLot;
import com.parking.parkingservice.service.ParkingLotService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/parking-lots")
public class ParkingLotController {

    private final ParkingLotService service;

    public ParkingLotController(ParkingLotService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ParkingLot> create(@RequestBody ParkingLot parkingLot) {
        return ResponseEntity.ok(service.createParkingLot(parkingLot));
    }

    @GetMapping
    public ResponseEntity<List<ParkingLot>> getAll() {
        return ResponseEntity.ok(service.getAllParkingLots());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ParkingLot> getById(@PathVariable Long id) {
        ParkingLot lot = service.getParkingLotById(id); // Bạn nhớ tạo hàm này bên Service nhé
        if (lot != null) {
            return ResponseEntity.ok(lot);
        }
        return ResponseEntity.notFound().build();
    }
}

