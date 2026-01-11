package com.tpv.backend.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundResponse {
    private Long id;
    private Long transactionId;
    private BigDecimal amount;
    private BigDecimal totalRefunded;
    private BigDecimal transactionAmount;
    private String reason;
    private String transactionStatus;
    private LocalDateTime createdAt;
}
