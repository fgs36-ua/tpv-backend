package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta al iniciar un pago, contiene URL de redirección y token")
public class PaymentInitResponse {
    @Schema(description = "URL de checkout donde redirigir al cliente", example = "https://tpv.com/checkout/abc123")
    private String paymentUrl;

    @Schema(description = "Token único de la sesión de pago", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    private String token;
}