package com.tpv.backend.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRefundsResponse {
    private Long transactionId;
    private BigDecimal transactionAmount;
    private BigDecimal totalRefunded;
    private BigDecimal availableToRefund;
    private String transactionStatus;
    private List<RefundDetail> refunds;
}
