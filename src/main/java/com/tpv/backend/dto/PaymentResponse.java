package com.tpv.backend.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    private boolean success;    // ¿Fue bien?
    private String message;     // "Pago aceptado" o "Saldo insuficiente"
    private Long transactionId; // El ticket del pago
}