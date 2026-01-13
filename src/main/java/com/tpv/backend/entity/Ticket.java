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
@Table(name = "tickets")
@Schema(description = "Ticket de soporte técnico")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID del ticket", example = "1")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "merchant_id", nullable = false)
    @JsonIgnoreProperties({"apiKeySecret", "passwordHash", "plan"})
    @Schema(description = "Comercio que creó el ticket")
    private Merchant merchant;

    @ManyToOne
    @JoinColumn(name = "technician_id")
    @Schema(description = "Técnico asignado al ticket (puede ser null)")
    private Technician technician;

    @Column(nullable = false)
    @Schema(description = "Asunto del ticket", example = "Error al procesar pago")
    private String subject;

    @Schema(description = "Descripción detallada del problema")
    private String description;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Schema(description = "Estado actual del ticket", example = "OPEN")
    private TicketStatus status = TicketStatus.OPEN;

    @Column(name = "created_at")
    @Schema(description = "Fecha de creación del ticket")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    @Schema(description = "Fecha de última actualización")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum TicketStatus {
        OPEN, IN_PROCESS, PENDING_EXTERNAL, RESOLVED, CLOSED
    }
}