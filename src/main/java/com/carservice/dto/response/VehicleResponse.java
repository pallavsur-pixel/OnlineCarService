package com.carservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleResponse {

    private Long id;
    private Long customerId;
    private String customerName;
    private String make;
    private String model;
    private int year;
    private String licensePlate;
    private LocalDateTime createdAt;
}
