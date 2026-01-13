package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Petición de reembolso desde comercio externo vía API")
public class ExternalRefundRequest {

    @NotBlank
    @Schema(description = "Token de la transacción original (devuelto en /init)", example = "a1b2c3d4-...")
    private String transactionToken;

    @NotNull
    @DecimalMin("0.01")
    @Schema(description = "Cantidad a devolver", example = "15.50")
    private BigDecimal amount;
}