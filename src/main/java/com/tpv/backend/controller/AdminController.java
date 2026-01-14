package com.tpv.backend.controller;

import com.tpv.backend.dto.MerchantResponse;
import com.tpv.backend.dto.MerchantUpdateRequest;
import com.tpv.backend.dto.MerchantsChartResponse;
import com.tpv.backend.dto.TechnicianRequest;
import com.tpv.backend.dto.TicketsChartResponse;
import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.Technician;
import com.tpv.backend.service.AdminService;
import com.tpv.backend.service.AdminStatsService;
import com.tpv.backend.service.AdminStatsService.StatsPeriod;
import com.tpv.backend.service.MerchantService;
import com.tpv.backend.service.TechnicianService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
    @Autowired
    private AdminStatsService adminStatsService;

    @GetMapping("/merchants")
    @Operation(summary = "Listar Comercios", description = "Ver todas las empresas paginadas. Permite búsqueda por nombre fiscal o email.")
    public ResponseEntity<Page<MerchantResponse>> getAllMerchants(
            @Parameter(description = "Texto para buscar por nombre fiscal o email")
            @RequestParam(required = false) String search,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {

        Page<Merchant> page = (search != null && !search.isBlank())
                ? merchantService.searchMerchants(search.trim(), pageable)
                : merchantService.getAllMerchants(pageable);

        return ResponseEntity.ok(page.map(MerchantResponse::fromEntity));
    }

    @PutMapping("/merchants/{id}/status")
    @Operation(summary = "Actualizar Estado de Comercio", description = "Cambiar el estado de un comercio y notificarle por email.")
    public ResponseEntity<MerchantResponse> updateMerchantStatus(@PathVariable Integer id, @RequestParam String status) {
        Merchant merchant = merchantService.updateMerchantStatus(id, status);
        return ResponseEntity.ok(MerchantResponse.fromEntity(merchant));
    }

    @PutMapping("/merchants/{id}")
    @Operation(summary = "Editar Comercio", description = "Modificar datos de un cliente (Admin).")
    public ResponseEntity<MerchantResponse> updateMerchant(@PathVariable Integer id, @Valid @RequestBody MerchantUpdateRequest datosNuevos) {
        Merchant merchant = merchantService.updateMerchantByAdmin(id, datosNuevos);
        return ResponseEntity.ok(MerchantResponse.fromEntity(merchant));
    }

    @GetMapping("/technicians")
    @Operation(summary = "Listar Equipo Técnico", description = "Ver todos los empleados.")
    public ResponseEntity<Page<Technician>> getAllTechnicians(
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(technicianService.getAllTechnicians(pageable));
    }

    @PostMapping("/technicians")
    @Operation(summary = "Contratar Técnico", description = "Dar de alta un nuevo empleado de soporte.")
    public ResponseEntity<Technician> createTechnician(@Valid @RequestBody TechnicianRequest request) {
        return ResponseEntity.ok(technicianService.createTechnician(request));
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

    @GetMapping("/stats/merchants")
    @Operation(
        summary = "Estadísticas de nuevos comercios",
        description = "Obtiene nuevos comercios registrados por día para gráfica. " +
                      "Períodos: WEEK (7 días), MONTH (30 días), YEAR (365 días), ALL"
    )
    public ResponseEntity<MerchantsChartResponse> getMerchantsChartStats(
            @Parameter(description = "Período de tiempo: WEEK, MONTH, YEAR, ALL")
            @RequestParam(defaultValue = "MONTH") StatsPeriod period) {

        return ResponseEntity.ok(adminStatsService.getMerchantsChartStats(period));
    }

    @GetMapping("/stats/tickets")
    @Operation(
        summary = "Estadísticas de tickets",
        description = "Obtiene tickets abiertos y cerrados por día para gráfica. " +
                      "Períodos: WEEK (7 días), MONTH (30 días), YEAR (365 días), ALL"
    )
    public ResponseEntity<TicketsChartResponse> getTicketsChartStats(
            @Parameter(description = "Período de tiempo: WEEK, MONTH, YEAR, ALL")
            @RequestParam(defaultValue = "MONTH") StatsPeriod period) {

        return ResponseEntity.ok(adminStatsService.getTicketsChartStats(period));
    }
}