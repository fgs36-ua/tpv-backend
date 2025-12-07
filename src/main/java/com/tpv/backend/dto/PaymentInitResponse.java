package com.tpv.backend.dto;

import lombok.Data;

@Data
public class PaymentInitResponse {
    private String paymentUrl; // La URL de tu Vue donde redirigen al usuario
    private String token;      // El ID de la sesión
}