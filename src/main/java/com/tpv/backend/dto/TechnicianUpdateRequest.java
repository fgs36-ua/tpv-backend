package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Petición para actualizar datos de un técnico")
public class TechnicianUpdateRequest {

    @NotBlank
    @Schema(description = "Nombre completo del técnico", example = "Nombre")
    private String fullName;

    @Email
    @NotBlank
    @Schema(description = "Nuevo email", example = "nombre@tpv.com")
    private String email;
}