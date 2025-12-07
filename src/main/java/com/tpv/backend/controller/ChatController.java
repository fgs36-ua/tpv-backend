package com.tpv.backend.controller;

import com.tpv.backend.dto.MessageRequest;
import com.tpv.backend.entity.TicketMessage;
import com.tpv.backend.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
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
    @Operation(summary = "Leer conversación", description = "Obtiene todos los mensajes de un ticket ordenados cronológicamente.")
    public ResponseEntity<List<TicketMessage>> getChat(@PathVariable Long ticketId) {
        List<TicketMessage> chat = chatService.getChatHistory(ticketId);
        return ResponseEntity.ok(chat);
    }
}