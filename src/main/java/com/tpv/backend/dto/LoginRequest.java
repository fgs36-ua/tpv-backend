package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Petición de inicio de sesión")
public class LoginRequest {
    @Schema(description = "Email del comercio o técnico", example = "tienda@gmail.com")
    private String email;

    @Schema(description = "Contraseña de la cuenta", example = "123456")
    private String password;
}