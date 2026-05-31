package com.parking.parkingservice.service;

import com.parking.parkingservice.entity.ParkingLot;
import com.parking.parkingservice.repository.ParkingLotRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional; // Cần import thêm thư viện này

@Service
public class ParkingLotService {

    private final ParkingLotRepository repository;

    public ParkingLotService(ParkingLotRepository repository) {
        this.repository = repository;
    }

    public ParkingLot createParkingLot(ParkingLot parkingLot) {
        return repository.save(parkingLot);
    }

    public List<ParkingLot> getAllParkingLots() {
        return repository.findAll();
    }

    // --- HÀM MỚI ĐƯỢC THÊM VÀO ---
    public ParkingLot getParkingLotById(Long id) {
        // Tìm trong repository, nếu không thấy thì trả về null
        return repository.findById(id).orElse(null);
    }
}