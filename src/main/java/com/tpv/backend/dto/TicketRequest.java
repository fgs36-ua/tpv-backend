package com.tpv.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TicketRequest {
    @NotNull
    private Integer merchantId; // Quién abre la incidencia

    @NotBlank
    private String subject;     // "No me funciona el cobro"

    @NotBlank
    private String description; // "He intentado cobrar 50 euros y..."
}