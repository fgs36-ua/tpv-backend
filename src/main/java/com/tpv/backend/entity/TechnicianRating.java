package com.tpv.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "technician_ratings")
@Schema(description = "Valoración de un técnico tras el cierre de un ticket")
public class TechnicianRating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID de la valoración", example = "1")
    private Long id;

    @OneToOne
    @JoinColumn(name = "ticket_id", nullable = false, unique = true)
    @JsonIgnoreProperties({"merchant", "technician", "description"})
    @Schema(description = "Ticket asociado a la valoración")
    private Ticket ticket;

    @ManyToOne
    @JoinColumn(name = "technician_id", nullable = false)
    @JsonIgnoreProperties({"passwordHash", "isAvailable", "active"})
    @Schema(description = "Técnico valorado")
    private Technician technician;

    @ManyToOne
    @JoinColumn(name = "merchant_id", nullable = false)
    @JsonIgnoreProperties({"apiKeySecret", "passwordHash", "plan", "phone"})
    @Schema(description = "Comercio que realizó la valoración")
    private Merchant merchant;

    @Column(nullable = false)
    @Schema(description = "Puntuación del 1 al 5", example = "5", minimum = "1", maximum = "5")
    private Integer rating;

    @Column(columnDefinition = "TEXT")
    @Schema(description = "Comentario u observaciones opcionales", example = "Excelente atención, resolvió mi problema rápidamente")
    private String comment;

    @Column(name = "created_at")
    @Schema(description = "Fecha de creación de la valoración")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
