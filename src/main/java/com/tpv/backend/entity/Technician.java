package com.tpv.backend.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "technicians")
@Schema(description = "Técnico de soporte del sistema")
public class Technician {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID del técnico", example = "1")
    private Integer id;

    @Column(name = "full_name", nullable = false)
    @Schema(description = "Nombre completo del técnico", example = "Saúl Conejo")
    private String fullName;

    @Column(unique = true, nullable = false)
    @Schema(description = "Email del técnico", example = "saul@tpv.com")
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "password_hash", nullable = false)
    @Schema(hidden = true)
    private String passwordHash;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Schema(description = "Rol del técnico en el sistema", example = "SUPPORT")
    private TechnicianRole role = TechnicianRole.SUPPORT;

    @Builder.Default
    @Column(name = "is_available")
    @Schema(description = "Indica si está disponible para recibir tickets", example = "true")
    private Boolean isAvailable = true;

    @Builder.Default
    @Column(name = "active")
    @Schema(description = "Indica si la cuenta está activa", example = "true")
    private Boolean active = true;

    public enum TechnicianRole {
        ADMIN, SUPPORT
    }
}