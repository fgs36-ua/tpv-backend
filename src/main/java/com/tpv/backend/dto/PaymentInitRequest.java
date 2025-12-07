package com.tpv.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PaymentInitRequest {
    @NotNull
    @Min(0)
    private Double amount;

    @NotBlank
    private String callbackUrl;

    private String externalReference;
}