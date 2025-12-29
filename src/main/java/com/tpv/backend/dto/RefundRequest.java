package com.tpv.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundRequest {
    @NotNull
    private Long transactionId; // ¿Qué pago queremos devolver?

    @NotNull
    @Positive
    private BigDecimal amount;  // ¿Cuánto devolvemos?

    private String reason;      // Motivo (opcional)
}