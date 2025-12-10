package com.tpv.backend.controller;

import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.Technician;
import com.tpv.backend.repository.MerchantRepository;
import com.tpv.backend.repository.TechnicianRepository;
import com.tpv.backend.repository.TicketRepository;
import com.tpv.backend.repository.TransactionRepository;
import com.tpv.backend.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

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
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private EmailService emailService;

    @Value("${frontend.url}")
    private String frontendUrl;

    // GESTIÓN DE COMERCIOS

    @GetMapping("/merchants")
    @Operation(summary = "Listar Comercios", description = "Ver todas las empresas paginadas.")
    public ResponseEntity<Page<Merchant>> getAllMerchants(
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {

        Page<Merchant> page = merchantRepository.findAll(pageable);

        page.forEach(m -> m.setApiKeySecret("sk_********************************"));

        return ResponseEntity.ok(page);
    }

    // VALIDAR COMERCIO CON EMAIL
    @PutMapping("/merchants/{id}/status")
    @Operation(summary = "Actualizar Estado de Comercio", description = "Cambiar el estado de un comercio y notificarle por email.")
    public ResponseEntity<Merchant> updateMerchantStatus(@PathVariable Integer id, @RequestParam String status) {
        Merchant merchant = merchantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado"));

        try {
            Merchant.MerchantStatus newStatus = Merchant.MerchantStatus.valueOf(status.toUpperCase());
            merchant.setStatus(newStatus);

            // Enviar Email Real
            if (newStatus == Merchant.MerchantStatus.ACTIVE) {
                String asunto = "¡Bienvenido a TPV! Tu cuenta ha sido activada";
                String cuerpo = "Hola " + merchant.getFiscalName() + ",\n\n" +
                        "El administrador ha validado tu documentación.\n" +
                        "Ya puedes iniciar sesión en la plataforma para obtener tus API Keys y empezar a cobrar.\n\n" +
                        "Accede aquí: " + frontendUrl + "/login";

                emailService.sendEmail(merchant.getContactEmail(), asunto, cuerpo);

            } else if (newStatus == Merchant.MerchantStatus.BLOCKED) {
                String asunto = "AVISO: Cuenta Suspendida";
                String cuerpo = "Hola,\n\n" +
                        "Tu cuenta de comercio ha sido bloqueada por incumplir los términos de servicio.\n" +
                        "Si crees que es un error, contacta con soporte.";

                emailService.sendEmail(merchant.getContactEmail(), asunto, cuerpo);
            }

        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Estado inválido. Usa: PENDING, ACTIVE, BLOCKED");
        }

        return ResponseEntity.ok(merchantRepository.save(merchant));
    }

    // GESTIÓN DE TÉCNICOS (CRUD)

    @GetMapping("/technicians")
    @Operation(summary = "Listar Equipo Técnico", description = "Ver todos los empleados.")
    public ResponseEntity<Page<Technician>> getAllTechnicians(
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(technicianRepository.findAll(pageable));
    }

    @PostMapping("/technicians")
    @Operation(summary = "Contratar Técnico", description = "Dar de alta un nuevo empleado de soporte.")
    public ResponseEntity<Technician> createTechnician(@RequestBody Technician tech) {
        // Validamos que venga con rol, si no, le ponemos SUPPORT por defecto
        if (tech.getRole() == null) {
            tech.setRole(Technician.TechnicianRole.SUPPORT);
        }
        tech.setPasswordHash(passwordEncoder.encode(tech.getPasswordHash()));
        return ResponseEntity.ok(technicianRepository.save(tech));
    }

    @DeleteMapping("/technicians/{id}")
    @Operation(summary = "Despedir Técnico (Baja)", description = "Desactiva la cuenta del técnico para que no pueda acceder ni recibir tickets, pero mantiene su histórico.")
    public ResponseEntity<Void> deleteTechnician(@PathVariable Integer id) {
        Technician tech = technicianRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Técnico no encontrado"));

        tech.setActive(false);
        tech.setAvailable(false);

        technicianRepository.save(tech);

        return ResponseEntity.noContent().build();
    }

    // DASHBOARD GLOBAL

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

    @PutMapping("/technicians/{id}")
    @Operation(summary = "Editar Técnico", description = "Modificar datos de un empleado.")
    public ResponseEntity<Technician> updateTechnician(@PathVariable Integer id, @RequestBody Technician techDetails) {
        Technician tech = technicianRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Técnico no encontrado"));

        tech.setFullName(techDetails.getFullName());
        tech.setEmail(techDetails.getEmail());
        tech.setAvailable(techDetails.isAvailable());
        tech.setActive(techDetails.isActive());

        if (techDetails.getRole() != null) {
            tech.setRole(techDetails.getRole());
        }

        // Si manda contraseña nueva, la encriptamos
        if (techDetails.getPasswordHash() != null && !techDetails.getPasswordHash().isBlank()) {
            tech.setPasswordHash(passwordEncoder.encode(techDetails.getPasswordHash()));
        }

        return ResponseEntity.ok(technicianRepository.save(tech));
    }
}