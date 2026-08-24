package com.carservice.dto.response;

import com.carservice.enums.ServiceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    private Long id;
    private Long serviceRequestId;
    private Long customerId;
    private ServiceType serviceType;
    private BigDecimal amount;
    private LocalDateTime paidAt;
}
