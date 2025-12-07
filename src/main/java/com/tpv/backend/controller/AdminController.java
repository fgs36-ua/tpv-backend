package com.tpv.backend.controller;

import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.Technician;
import com.tpv.backend.repository.MerchantRepository;
import com.tpv.backend.repository.TechnicianRepository;
import com.tpv.backend.repository.TicketRepository;
import com.tpv.backend.repository.TransactionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Panel Webmaster", description = "Gestión de usuarios, validación y dashboard global (Solo ADMIN)")
public class AdminController {

    @Autowired
    private MerchantRepository merchantRepository;
    @Autowired
    private TechnicianRepository technicianRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private TicketRepository ticketRepository;

    // ==========================
    // 1. GESTIÓN DE COMERCIOS
    // ==========================

    @GetMapping("/merchants")
    @Operation(summary = "Listar Comercios", description = "Ver todas las empresas para validar las pendientes.")
    public ResponseEntity<List<Merchant>> getAllMerchants() {
        // Al devolver los comercios, verás sus claves API.
        // Como es el Admin, está permitido.
        return ResponseEntity.ok(merchantRepository.findAll());
    }

    @PutMapping("/merchants/{id}/status")
    @Operation(summary = "Validar/Bloquear Comercio", description = "Cambiar estado a ACTIVE o BLOCKED. Simula envío de email.")
    public ResponseEntity<Merchant> updateMerchantStatus(@PathVariable Integer id, @RequestParam String status) {
        Merchant merchant = merchantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado"));

        try {
            Merchant.MerchantStatus newStatus = Merchant.MerchantStatus.valueOf(status.toUpperCase());
            merchant.setStatus(newStatus);

            // Simulación de Email
            if (newStatus == Merchant.MerchantStatus.BLOCKED) {
                System.out.println("📧 [SIMULACIÓN] Email enviado a " + merchant.getContactEmail() + ": Su cuenta ha sido BLOQUEADA.");
            } else if (newStatus == Merchant.MerchantStatus.ACTIVE) {
                System.out.println("📧 [SIMULACIÓN] Email enviado a " + merchant.getContactEmail() + ": ¡Bienvenido! Su cuenta está ACTIVA.");
            }

        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Estado inválido. Usa: PENDING, ACTIVE, BLOCKED");
        }

        return ResponseEntity.ok(merchantRepository.save(merchant));
    }

    // ==========================
    // 2. GESTIÓN DE TÉCNICOS (CRUD)
    // ==========================

    @GetMapping("/technicians")
    @Operation(summary = "Listar Equipo Técnico", description = "Ver todos los empleados.")
    public ResponseEntity<List<Technician>> getAllTechnicians() {
        return ResponseEntity.ok(technicianRepository.findAll());
    }

    @PostMapping("/technicians")
    @Operation(summary = "Contratar Técnico", description = "Dar de alta un nuevo empleado de soporte.")
    public ResponseEntity<Technician> createTechnician(@RequestBody Technician tech) {
        // Validamos que venga con rol, si no, le ponemos SUPPORT por defecto
        if (tech.getRole() == null) {
            tech.setRole(Technician.TechnicianRole.SUPPORT);
        }
        // En un proyecto real, aquí cifraríamos la contraseña
        return ResponseEntity.ok(technicianRepository.save(tech));
    }

    @DeleteMapping("/technicians/{id}")
    @Operation(summary = "Despedir Técnico", description = "Elimina un técnico del sistema.")
    public ResponseEntity<Void> deleteTechnician(@PathVariable Integer id) {
        if (!technicianRepository.existsById(id)) {
            throw new RuntimeException("Técnico no encontrado");
        }
        technicianRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ==========================
    // 3. DASHBOARD GLOBAL
    // ==========================

    @GetMapping("/dashboard")
    @Operation(summary = "Métricas Globales", description = "Datos resumen para el Webmaster.")
    public ResponseEntity<Map<String, Object>> getGlobalDashboard() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("total_comercios", merchantRepository.count());
        stats.put("total_tecnicos", technicianRepository.count());
        stats.put("total_tickets", ticketRepository.count());
        stats.put("total_transacciones", transactionRepository.count());

        // Un extra: contar comercios pendientes de validar
        long pendientes = merchantRepository.findAll().stream()
                .filter(m -> m.getStatus() == Merchant.MerchantStatus.PENDING).count();
        stats.put("comercios_pendientes", pendientes);

        return ResponseEntity.ok(stats);
    }

    @PutMapping("/merchants/{id}")
    @Operation(summary = "Editar Comercio", description = "Modificar datos de un cliente (Admin).")
    public ResponseEntity<Merchant> updateMerchant(@PathVariable Integer id, @Valid @RequestBody Merchant datosNuevos) {
        Merchant merchant = merchantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado"));

        // Actualizamos solo lo editable
        merchant.setFiscalName(datosNuevos.getFiscalName());
        merchant.setContactEmail(datosNuevos.getContactEmail());
        merchant.setPhone(datosNuevos.getPhone());

        // No tocamos password ni API Keys aquí por seguridad

        return ResponseEntity.ok(merchantRepository.save(merchant));
    }
}