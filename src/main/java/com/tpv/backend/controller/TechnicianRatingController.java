package com.tpv.backend.controller;

import com.tpv.backend.dto.RatingRequest;
import com.tpv.backend.dto.RatingResponse;
import com.tpv.backend.dto.TechnicianRatingStatsResponse;
import com.tpv.backend.entity.TechnicianRating;
import com.tpv.backend.service.TechnicianRatingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/ratings")
@Tag(name = "Valoraciones de Técnicos", description = "Gestión de valoraciones tras el cierre de tickets")
public class TechnicianRatingController {

    @Autowired
    private TechnicianRatingService ratingService;

    // Crear una valoración para un técnico tras el cierre de un ticket.
    @PostMapping
    @PreAuthorize("hasRole('MERCHANT')")
    @Operation(
            summary = "Valorar técnico",
            description = "Permite al comercio valorar al técnico que atendió su ticket cerrado."
    )
    public ResponseEntity<TechnicianRating> createRating(@Valid @RequestBody RatingRequest request) {
        TechnicianRating rating = ratingService.createRating(request);
        return ResponseEntity.ok(rating);
    }

    //Obtener las valoraciones del técnico logueado.
    @GetMapping("/my-ratings")
    @PreAuthorize("hasAnyRole('SUPPORT', 'ADMIN')")
    @Operation(
            summary = "Mis valoraciones",
            description = "Devuelve las valoraciones recibidas por el técnico logueado."
    )
    public ResponseEntity<TechnicianRatingStatsResponse> getMyRatings(
            @ParameterObject @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(ratingService.getMyRatings(pageable));
    }

    // Obtener las valoraciones de un técnico específico.
    @GetMapping("/technician/{technicianId}")
    @PreAuthorize("hasAnyRole('SUPPORT', 'ADMIN')")
    @Operation(
            summary = "Valoraciones de un técnico",
            description = "Devuelve las estadísticas y valoraciones de un técnico específico."
    )
    public ResponseEntity<TechnicianRatingStatsResponse> getRatingsByTechnician(
            @PathVariable Integer technicianId,
            @ParameterObject @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(ratingService.getRatingsByTechnicianId(technicianId, pageable));
    }

    // Verificar si existe valoración para un ticket.
    @GetMapping("/ticket/{ticketId}")
    @Operation(
            summary = "Valoración de un ticket",
            description = "Devuelve la valoración asociada a un ticket si existe."
    )
    public ResponseEntity<?> getRatingByTicket(@PathVariable Long ticketId) {
        Optional<RatingResponse> rating = ratingService.getRatingByTicketId(ticketId);
        if (rating.isPresent()) {
            return ResponseEntity.ok(rating.get());
        }
        return ResponseEntity.ok(Collections.singletonMap("rated", false));
    }

    // Verificar rápidamente si un ticket ya fue valorado.
    @GetMapping("/ticket/{ticketId}/exists")
    @Operation(
            summary = "¿Ticket valorado?",
            description = "Verifica si ya existe una valoración para el ticket especificado."
    )
    public ResponseEntity<Map<String, Boolean>> isTicketRated(@PathVariable Long ticketId) {
        boolean rated = ratingService.isTicketRated(ticketId);
        return ResponseEntity.ok(Collections.singletonMap("rated", rated));
    }
}
