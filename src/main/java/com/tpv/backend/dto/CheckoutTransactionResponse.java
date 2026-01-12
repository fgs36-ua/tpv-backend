package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta de transacción para el checkout (incluye callbackUrl)")
public class CheckoutTransactionResponse {

    @Schema(description = "Nombre fiscal del comercio", example = "Tienda ABC S.L.")
    private String merchantFiscalName;

    @Schema(description = "Importe a cobrar", example = "99.99")
    private BigDecimal amount;

    @Schema(description = "Moneda", example = "EUR")
    private String currency;

    @Schema(description = "Estado de la transacción", example = "PENDING")
    private String status;

    @Schema(description = "URL de callback para redirección tras el pago")
    private String callbackUrl;

    @Schema(description = "Referencia externa del comercio", example = "ORDER-12345")
    private String externalReference;

    @Schema(description = "Fecha de creación de la transacción")
    private LocalDateTime createdAt;
}
