package com.tpv.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
@Entity
@Table(name = "technicians")
public class Technician {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(unique = true, nullable = false)
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    private TechnicianRole role = TechnicianRole.SUPPORT;

    // Para el Round Robin: si está false, no le asignamos tickets
    @Column(name = "is_available")
    private boolean isAvailable = true;

    @Column(name = "active")
    private boolean active = true;

    public enum TechnicianRole {
        ADMIN, SUPPORT
    }
}