package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Petición para actualizar datos del comercio")
public class MerchantUpdateRequest {

    @NotBlank
    @Schema(description = "Nombre fiscal de la empresa", example = "Tienda S.L.")
    private String fiscalName;

    @Email
    @NotBlank
    @Schema(description = "Nuevo email de contacto", example = "info@tienda.com")
    private String contactEmail;

    @Schema(description = "Teléfono de contacto", example = "+34 600 123 456")
    private String phone;
}