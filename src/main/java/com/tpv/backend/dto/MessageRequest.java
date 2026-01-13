package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Petición para enviar un mensaje en un ticket de soporte")
public class MessageRequest {
    @NotNull
    @Schema(description = "ID del ticket al que enviar el mensaje", example = "1")
    private Long ticketId;

    @NotBlank
    @Schema(description = "Contenido del mensaje", example = "Gracias por la ayuda")
    private String content;

    @NotNull
    @Schema(description = "Tipo de remitente del mensaje", example = "MERCHANT", allowableValues = {"MERCHANT", "TECHNICIAN"})
    private String senderType;
}