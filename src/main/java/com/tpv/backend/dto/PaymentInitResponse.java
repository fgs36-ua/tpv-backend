package com.tpv.backend.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentInitResponse {
    private String paymentUrl; // La URL de tu Vue donde redirigen al usuario
    private String token;      // El ID de la sesión
}