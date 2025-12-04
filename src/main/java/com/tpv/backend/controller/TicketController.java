package com.tpv.backend.controller;

import com.tpv.backend.dto.TicketRequest;
import com.tpv.backend.entity.Ticket;
import com.tpv.backend.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tickets")
@Tag(name = "Soporte Técnico", description = "Gestión de incidencias y asignación automática")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @PostMapping
    @Operation(summary = "Crear un nuevo ticket", description = "El sistema asignará automáticamente un técnico disponible (Round Robin).")
    public ResponseEntity<Ticket> createTicket(@RequestBody TicketRequest request) {
        Ticket ticket = ticketService.createTicket(request);
        return ResponseEntity.ok(ticket);
    }
}