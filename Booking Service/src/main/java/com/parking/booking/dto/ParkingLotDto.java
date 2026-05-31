package com.parking.booking.dto;

public class ParkingLotDto {
    private Long id;
    private String name;
    private String address;
    private int capacity;

    // Constructor rỗng (bắt buộc để thư viện Jackson chuyển đổi JSON)
    public ParkingLotDto() {
    }

    // Constructor đầy đủ (để khởi tạo đối tượng)
    public ParkingLotDto(Long id, String name, String address, int capacity) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.capacity = capacity;
    }

    // Getter và Setter (để Spring lấy/gán dữ liệu)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
}
