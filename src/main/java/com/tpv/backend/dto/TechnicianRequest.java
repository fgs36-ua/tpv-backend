package com.tpv.backend.dto;

import com.tpv.backend.entity.Technician;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TechnicianRequest {

    @NotBlank(message = "El nombre completo es obligatorio")
    private String fullName;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email debe ser válido")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    private String password;

    private Technician.TechnicianRole role;

    public Technician toEntity() {
        return Technician.builder()
                .fullName(this.fullName)
                .email(this.email)
                .passwordHash(this.password)
                .role(this.role != null ? this.role : Technician.TechnicianRole.SUPPORT)
                .isAvailable(true)
                .active(true)
                .build();
    }
}
