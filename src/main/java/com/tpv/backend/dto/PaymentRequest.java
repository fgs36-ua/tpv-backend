package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import jakarta.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Petición de pago desde el checkout")
public class PaymentRequest {
    @NotNull
    @Schema(description = "Token de la transacción creada previamente", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    private String token;

    @NotNull
    @Schema(description = "Número de tarjeta del cliente", example = "4111111111111111")
    private String cardNumber;
}