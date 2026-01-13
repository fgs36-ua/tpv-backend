package com.tpv.backend.dto;

import com.tpv.backend.entity.Technician;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Petición para crear un nuevo técnico")
public class TechnicianRequest {

    @NotBlank(message = "El nombre completo es obligatorio")
    @Schema(description = "Nombre completo del técnico", example = "Javier Sánchez")
    private String fullName;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email debe ser válido")
    @Schema(description = "Email del técnico", example = "javier@tpv.com")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Schema(description = "Contraseña inicial del técnico", example = "contraseñaSegura123")
    private String password;

    @Schema(description = "Rol del técnico", example = "SUPPORT", allowableValues = {"ADMIN", "SUPPORT"})
    private Technician.TechnicianRole role;

    public Technician toEntity() {
        return Technician.builder()
                .fullName(this.fullName)
                .email(this.email)
                .role(this.role != null ? this.role : Technician.TechnicianRole.SUPPORT)
                .isAvailable(true)
                .active(true)
                .build();
    }
}
