package com.tpv.backend.controller;

import com.tpv.backend.dto.TicketRequest;
import com.tpv.backend.entity.Ticket;
import com.tpv.backend.service.TicketService;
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

import java.util.List; // <--- FALTABA ESTO

@RestController
@RequestMapping("/api/v1/tickets")
@Tag(name = "Soporte Técnico", description = "Gestión de incidencias y asignación automática")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @PostMapping
    @Operation(summary = "Crear un nuevo ticket", description = "El sistema asignará automáticamente un técnico disponible.")
    public ResponseEntity<Ticket> createTicket(@Valid @RequestBody TicketRequest request) {
        Ticket ticket = ticketService.createTicket(request);
        return ResponseEntity.ok(ticket);
    }

    // Listar mis tickets
    @GetMapping("/me")
    @Operation(summary = "Mis Tickets", description = "Devuelve los tickets paginados. Por defecto ordenados por fecha de actualización.")
    public ResponseEntity<Page<Ticket>> getMyTickets(
            @ParameterObject @PageableDefault(size = 10, sort = "updatedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ticketService.getMyTickets(pageable));
    }

    // Delegar ticket a otro técnico
    @PutMapping("/{id}/assign/{technicianId}")
    @Operation(summary = "Delegar Ticket", description = "Un técnico pasa su ticket a otro compañero.")
    public ResponseEntity<Ticket> delegateTicket(@PathVariable Long id, @PathVariable Integer technicianId) {
        return ResponseEntity.ok(ticketService.reassignTicket(id, technicianId));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Cambiar estado Ticket", description = "El técnico cambia el estado (ej: IN_PROCESS, RESOLVED).")
    public ResponseEntity<Ticket> updateTicketStatus(@PathVariable Long id, @RequestParam String status) {
        // Necesitas crear este método en TicketService
        Ticket ticket = ticketService.updateStatus(id, status);
        return ResponseEntity.ok(ticket);
    }
}