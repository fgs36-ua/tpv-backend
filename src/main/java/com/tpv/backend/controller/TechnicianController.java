package com.tpv.backend.controller;

import com.tpv.backend.dto.TechnicianUpdateRequest;
import com.tpv.backend.entity.Technician;
import com.tpv.backend.service.TechnicianService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/technicians")
@Tag(name = "Directorio de Técnicos", description = "Consultas operativas para el equipo de soporte")
public class TechnicianController {

    @Autowired
    private TechnicianService technicianService;

    @GetMapping
    @Operation(summary = "Listar Compañeros Activos", description = "Devuelve técnicos activos para delegar tickets.")
    public ResponseEntity<Page<Technician>> getActiveTechnicians(
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(technicianService.getActiveSupportTechnicians(pageable));
    }

    @GetMapping("/me")
    @Operation(summary = "Mi Perfil", description = "Devuelve los datos del técnico logueado.")
    public ResponseEntity<Technician> getMyProfile() {
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(technicianService.getTechnicianByEmail(emailLogueado));
    }

    @PutMapping("/me")
    @Operation(summary = "Editar Mis Datos", description = "Permite al técnico modificar su nombre y email.")
    public ResponseEntity<Technician> updateMyProfile(@Valid @RequestBody TechnicianUpdateRequest request) {
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(technicianService.updateMyProfile(emailLogueado, request));
    }
}