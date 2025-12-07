package com.tpv.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data // Lombok genera Getters, Setters y toString automáticamente
@Entity // Esto le dice a Spring que esta clase es una tabla de la BD
@Table(name = "merchants") // Nombre exacto de la tabla en MySQL
public class Merchant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "fiscal_name", nullable = false)
    private String fiscalName;

    @Column(name = "contact_email", unique = true, nullable = false)
    private String contactEmail;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    private String phone;

    // API Keys para la seguridad (Requisito del PDF)
    @Column(name = "api_key_public", unique = true)
    private String apiKeyPublic;

    @Column(name = "api_key_secret", unique = true)
    private String apiKeySecret;

    // Estado del comercio (PENDING, ACTIVE, BLOCKED)
    @Enumerated(EnumType.STRING)
    private MerchantStatus status = MerchantStatus.PENDING;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Se ejecuta antes de guardar en la BD para poner la fecha actual
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @Column(name = "plan_type")
    private String planType;

    // ENUM interno para los estados
    public enum MerchantStatus {
        PENDING, ACTIVE, BLOCKED
    }
}