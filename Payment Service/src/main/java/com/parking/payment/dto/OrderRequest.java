package com.parking.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor // CẦN THIẾT: Để Spring Boot tạo instance (cái khuôn)
@AllArgsConstructor // TỐT ĐỂ CÓ: Để khởi tạo nhanh nếu cần
public class OrderRequest {
    private String name;
    private int price;
}