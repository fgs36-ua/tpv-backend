package com.tpv.backend.controller;

import com.tpv.backend.dto.MerchantUpdateRequest;
import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.Plan;
import com.tpv.backend.service.MerchantService;
import com.tpv.backend.utils.AppConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/merchants")
@Tag(name = "Gestión de Comercios", description = "Operaciones del propio comercio")
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

    @GetMapping("/me")
    @Operation(summary = "Mi Perfil", description = "Devuelve los datos del comercio. La API Key secreta estará oculta por seguridad.")
    public ResponseEntity<Merchant> getMyProfile() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        Merchant merchant = merchantService.getMerchantByEmail(email);

        // Enmascarar la API Key secreta
        merchant.setApiKeySecret("sk_********************************");

        return ResponseEntity.ok(merchant);
    }

    @PutMapping("/regenerate-keys")
    @Operation(summary = "Regenerar API Keys", description = "Genera nuevas credenciales y las muestra por única vez. Las antiguas dejarán de funcionar.")
    public ResponseEntity<Merchant> regenerateKeys() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        return ResponseEntity.ok(merchantService.regenerateKeys(email));
    }

    @PutMapping("/me")
    @Operation(summary = "Editar Mis Datos", description = "Permite al comercio modificar su información básica (Nombre, Email, Teléfono).")
    public ResponseEntity<Merchant> updateMyProfile(@Valid @RequestBody MerchantUpdateRequest request) {
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        Merchant updatedMerchant = merchantService.updateMyProfile(emailLogueado, request);

        updatedMerchant.setApiKeySecret("sk_********************************");

        return ResponseEntity.ok(updatedMerchant);
    }

    @GetMapping("/me/plan")
    @Operation(summary = "Mi Plan de Suscripción", description = "Obtiene los detalles del plan actual del comercio (Precio, Límites, Nombre).")
    public ResponseEntity<Plan> getMyPlan() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(merchantService.getMerchantPlan(email));
    }
}