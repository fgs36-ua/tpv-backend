package com.tpv.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "ticket_messages")
@Schema(description = "Mensaje dentro de un ticket de soporte")
public class TicketMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID del mensaje", example = "1")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "ticket_id", nullable = false)
    @JsonIgnore
    @Schema(hidden = true)
    private Ticket ticket;

    @ManyToOne
    @JoinColumn(name = "author_technician_id")
    @JsonIgnoreProperties({"passwordHash", "tickets", "role", "available", "active", "createdAt"})
    @Schema(description = "Técnico autor del mensaje (si aplica)")
    private Technician authorTechnician;

    @Enumerated(EnumType.STRING)
    @Column(name = "sender_type", nullable = false)
    @Schema(description = "Tipo de remitente", example = "MERCHANT")
    private SenderType senderType;

    @Column(name = "message_body", nullable = false, columnDefinition = "TEXT")
    @Schema(description = "Contenido del mensaje", example = "Gracias por su ayuda")
    private String messageBody;

    @Column(name = "created_at")
    @Schema(description = "Fecha de envío del mensaje")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum SenderType {
        MERCHANT, TECHNICIAN
    }
}