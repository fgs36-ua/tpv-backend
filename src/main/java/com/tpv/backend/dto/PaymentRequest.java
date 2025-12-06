package com.tpv.backend.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;

@Data
public class PaymentRequest {
    @NotNull
    private Integer merchantId; // A quién pagamos

    @NotNull
    @Min(0)
    private Double amount;      // Cuánto pagamos

    @NotNull
    private String cardNumber;  // El número de tarjeta
}