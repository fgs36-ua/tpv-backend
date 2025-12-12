package com.tpv.backend.controller;

import com.tpv.backend.dto.TechnicianUpdateRequest;
import com.tpv.backend.entity.Technician;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import com.tpv.backend.repository.TechnicianRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/technicians")
@Tag(name = "Directorio de Técnicos", description = "Consultas operativas para el equipo de soporte")
public class TechnicianController {

    @Autowired
    private TechnicianRepository technicianRepository;

    @GetMapping
    @Operation(summary = "Listar Compañeros Activos", description = "Devuelve técnicos activos para delegar tickets.")
    public ResponseEntity<Page<Technician>> getActiveTechnicians(
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(technicianRepository.findByRoleAndActiveTrue(Technician.TechnicianRole.SUPPORT, pageable));
    }

    @GetMapping("/me")
    @Operation(summary = "Mi Perfil", description = "Devuelve los datos del técnico logueado.")
    public ResponseEntity<Technician> getMyProfile() {
        // Identificar al usuario logueado
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        // Buscar en la BD
        Technician tech = technicianRepository.findByEmail(emailLogueado)
                .orElseThrow(() -> new RuntimeException("Técnico no encontrado"));

        return ResponseEntity.ok(tech);
    }

    @PutMapping("/me")
    @Operation(summary = "Editar Mis Datos", description = "Permite al técnico modificar su nombre y email.")
    public ResponseEntity<Technician> updateMyProfile(@Valid @RequestBody TechnicianUpdateRequest request) {
        // Identificar al usuario logueado
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        Technician tech = technicianRepository.findByEmail(emailLogueado)
                .orElseThrow(() -> new RuntimeException("Técnico no encontrado"));

        // Si cambia el email, verificar que no esté ocupado
        if (!tech.getEmail().equals(request.getEmail()) &&
                technicianRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Ese email ya está registrado por otro técnico.");
        }

        // Actualizar
        tech.setFullName(request.getFullName());
        tech.setEmail(request.getEmail());

        return ResponseEntity.ok(technicianRepository.save(tech));
    }
}