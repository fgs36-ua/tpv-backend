package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Petición de registro de un nuevo comercio")
public class MerchantRegisterRequest {

    @NotBlank
    @Schema(description = "Nombre fiscal de la empresa", example = "Tienda S.L.")
    private String fiscalName;

    @Email
    @NotBlank
    @Schema(description = "Email de contacto (será el usuario)", example = "info@tienda.com")
    private String contactEmail;

    @NotBlank
    @Schema(description = "Contraseña para el panel", example = "mi_contraseña_segura")
    private String password;

    @Schema(description = "Teléfono de contacto", example = "+34 600 123 456")
    private String phone;
}