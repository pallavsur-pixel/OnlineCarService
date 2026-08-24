package com.carservice.dto.response;

import com.carservice.enums.ServiceStatus;
import com.carservice.enums.ServiceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminStatsResponse {

    private long totalCustomers;
    private BigDecimal totalRevenue;
    private Map<ServiceStatus, Long> requestsByStatus;
    private Map<ServiceType, Long> vehiclesByServiceType;
}
