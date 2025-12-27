package com.tpv.backend.controller;

import com.tpv.backend.dto.MessageRequest;
import com.tpv.backend.entity.TicketMessage;
import com.tpv.backend.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/chat")
@Tag(name = "Chat de Soporte", description = "Mensajería instantánea dentro de los tickets")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @PostMapping("/send")
    @Operation(summary = "Enviar mensaje", description = "Añade un mensaje a un ticket existente.")
    public ResponseEntity<TicketMessage> sendMessage(@Valid @RequestBody MessageRequest request) {
        TicketMessage message = chatService.sendMessage(request);
        return ResponseEntity.ok(message);
    }

    @GetMapping("/{ticketId}")
    @Operation(summary = "Ver historial (Paginado)", description = "Obtiene los mensajes paginados. Default: Más antiguos primero.")
    public ResponseEntity<Page<TicketMessage>> getHistory(
            @PathVariable Long ticketId,
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        // NOTA: Se invierte el orden para hacer un scroll infinito desde los mas nuevos hacia arriba

        return ResponseEntity.ok(chatService.getChatHistory(ticketId, pageable));
    }
}