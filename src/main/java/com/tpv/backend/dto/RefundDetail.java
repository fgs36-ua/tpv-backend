package com.tpv.backend.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundDetail {
    private Long id;
    private BigDecimal amount;
    private String reason;
    private LocalDateTime createdAt;
}
