package com.tpv.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageRequest {
    @NotNull
    private Long ticketId; // A qué chat va el mensaje

    @NotBlank
    private String content; // El texto del mensaje

    // En el futuro esto lo cogeremos del usuario logueado,
    // pero por ahora lo simulamos:
    @NotNull
    private String senderType; // "MERCHANT" o "TECHNICIAN"
}