package com.tpv.backend.dto;

import lombok.*;
import jakarta.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {
    @NotNull
    private String token;       // El token de la transacción creada previamente

    @NotNull
    private String cardNumber;  // El número de tarjeta
}