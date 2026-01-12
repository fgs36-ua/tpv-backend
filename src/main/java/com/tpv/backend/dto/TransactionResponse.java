package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta de transacción para el dashboard (sin datos sensibles)")
public class TransactionResponse {

    @Schema(description = "ID de la transacción", example = "123")
    private Long id;

    @Schema(description = "Nombre fiscal del comercio", example = "Tienda ABC S.L.")
    private String merchantFiscalName;

    @Schema(description = "Importe de la transacción", example = "99.99")
    private BigDecimal amount;

    @Schema(description = "Moneda", example = "EUR")
    private String currency;

    @Schema(description = "Últimos 4 dígitos de la tarjeta", example = "1234")
    private String cardLast4;

    @Schema(description = "Estado de la transacción", example = "COMPLETED")
    private String status;

    @Schema(description = "Razón del fallo (si aplica)", example = "Saldo insuficiente")
    private String failureReason;

    @Schema(description = "Referencia externa del comercio", example = "ORDER-12345")
    private String externalReference;

    @Schema(description = "Fecha de creación")
    private LocalDateTime createdAt;
}
