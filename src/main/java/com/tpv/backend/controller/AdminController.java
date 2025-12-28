package com.tpv.backend.controller;

import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.Technician;
import com.tpv.backend.service.AdminService;
import com.tpv.backend.service.MerchantService;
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
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Panel Webmaster", description = "Gestión de usuarios, validación y dashboard global (Solo ADMIN)")
public class AdminController {

    @Autowired
    private MerchantService merchantService;
    @Autowired
    private TechnicianService technicianService;
    @Autowired
    private AdminService adminService;

    @GetMapping("/merchants")
    @Operation(summary = "Listar Comercios", description = "Ver todas las empresas paginadas.")
    public ResponseEntity<Page<Merchant>> getAllMerchants(
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {

        Page<Merchant> page = merchantService.getAllMerchants(pageable);

        // Enmascarar keys para el listado del admin
        page.forEach(m -> m.setApiKeySecret("sk_********************************"));

        return ResponseEntity.ok(page);
    }

    @PutMapping("/merchants/{id}/status")
    @Operation(summary = "Actualizar Estado de Comercio", description = "Cambiar el estado de un comercio y notificarle por email.")
    public ResponseEntity<Merchant> updateMerchantStatus(@PathVariable Integer id, @RequestParam String status) {
        return ResponseEntity.ok(merchantService.updateMerchantStatus(id, status));
    }

    @PutMapping("/merchants/{id}")
    @Operation(summary = "Editar Comercio", description = "Modificar datos de un cliente (Admin).")
    public ResponseEntity<Merchant> updateMerchant(@PathVariable Integer id, @Valid @RequestBody Merchant datosNuevos) {
        return ResponseEntity.ok(merchantService.updateMerchantByAdmin(id, datosNuevos));
    }

    @GetMapping("/technicians")
    @Operation(summary = "Listar Equipo Técnico", description = "Ver todos los empleados.")
    public ResponseEntity<Page<Technician>> getAllTechnicians(
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(technicianService.getAllTechnicians(pageable));
    }

    @PostMapping("/technicians")
    @Operation(summary = "Contratar Técnico", description = "Dar de alta un nuevo empleado de soporte.")
    public ResponseEntity<Technician> createTechnician(@RequestBody Technician tech) {
        return ResponseEntity.ok(technicianService.createTechnician(tech));
    }

    @DeleteMapping("/technicians/{id}")
    @Operation(summary = "Despedir Técnico (Baja)", description = "Desactiva la cuenta del técnico para que no pueda acceder ni recibir tickets, pero mantiene su histórico.")
    public ResponseEntity<Void> deleteTechnician(@PathVariable Integer id) {
        technicianService.deactivateTechnician(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/technicians/{id}")
    @Operation(summary = "Editar Técnico", description = "Modificar datos de un empleado.")
    public ResponseEntity<Technician> updateTechnician(@PathVariable Integer id, @RequestBody Technician techDetails) {
        return ResponseEntity.ok(technicianService.updateTechnicianByAdmin(id, techDetails));
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Métricas Globales", description = "Datos resumen para el Webmaster.")
    public ResponseEntity<Map<String, Object>> getGlobalDashboard() {
        return ResponseEntity.ok(adminService.getGlobalDashboardStats());
    }
}