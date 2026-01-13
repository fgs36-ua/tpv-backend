package com.tpv.backend.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "subscription_plans")
@Schema(description = "Plan de suscripción para comercios")
public class Plan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID del plan", example = "1")
    private Integer id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    @Schema(description = "Tipo de plan", example = "STANDARD")
    private PlanType name;

    @Column(nullable = false)
    @Schema(description = "Precio mensual del plan", example = "29.99")
    private BigDecimal price;

    @Column(columnDefinition = "TEXT")
    @Schema(description = "Descripción del plan y sus características")
    private String description;

    public enum PlanType {
        BASIC, STANDARD, PREMIUM
    }
}