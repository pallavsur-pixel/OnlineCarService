package com.carservice.dto.response;

import com.carservice.enums.ServicePackageTier;
import com.carservice.enums.ServiceStatus;
import com.carservice.enums.ServiceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceRequestResponse {

    private Long id;
    private Long customerId;
    private String customerName;
    private VehicleResponse vehicle;
    private ServiceType serviceType;
    private ServicePackageTier servicePackage;
    private String inspectionProduct;
    private String cleaningProduct;
    private BigDecimal estimatedCost;
    private ServiceStatus status;
    private LocalDate scheduledDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
