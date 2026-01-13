package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Petición para iniciar un nuevo pago desde el comercio externo")
public class PaymentInitRequest {
    @NotNull
    @Min(0)
    @Schema(description = "Cantidad a cobrar", example = "49.99")
    private Double amount;

    @NotBlank
    @Schema(description = "URL donde redirigir al usuario tras el pago", example = "https://tienda.com/checkout/success")
    private String callbackUrl;

    @Schema(description = "Referencia interna del pedido de la tienda externa", example = "ORDER-5521")
    private String externalReference;
}