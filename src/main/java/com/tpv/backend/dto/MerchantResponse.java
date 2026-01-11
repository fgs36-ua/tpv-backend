package com.tpv.backend.dto;

import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.Plan;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Datos del comercio (sin información sensible)")
public class MerchantResponse {

    @Schema(description = "ID del comercio", example = "1")
    private Integer id;

    @Schema(description = "Nombre fiscal de la empresa", example = "Tienda S.L.")
    private String fiscalName;

    @Schema(description = "Email de contacto", example = "info@tienda.com")
    private String contactEmail;

    @Schema(description = "Teléfono de contacto", example = "+34 600 123 456")
    private String phone;

    @Schema(description = "Estado del comercio", example = "ACTIVE")
    private Merchant.MerchantStatus status;

    @Schema(description = "Fecha de creación")
    private LocalDateTime createdAt;

    @Schema(description = "Plan de suscripción del comercio")
    private Plan plan;

    public static MerchantResponse fromEntity(Merchant merchant) {
        return MerchantResponse.builder()
                .id(merchant.getId())
                .fiscalName(merchant.getFiscalName())
                .contactEmail(merchant.getContactEmail())
                .phone(merchant.getPhone())
                .status(merchant.getStatus())
                .createdAt(merchant.getCreatedAt())
                .plan(merchant.getPlan())
                .build();
    }
}
