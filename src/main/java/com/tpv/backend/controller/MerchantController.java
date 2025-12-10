package com.tpv.backend.controller;

import com.tpv.backend.entity.Merchant;
import com.tpv.backend.repository.MerchantRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/merchants")
@Tag(name = "Gestión de Comercios", description = "Operaciones del propio comercio")
public class MerchantController {

    @Autowired
    private MerchantRepository merchantRepository;

    @GetMapping("/me")
    @Operation(summary = "Mi Perfil", description = "Devuelve los datos del comercio. La API Key secreta estará oculta por seguridad.")
    public ResponseEntity<Merchant> getMyProfile() {
        // Identificar al usuario
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Merchant merchant = merchantRepository.findByContactEmail(email)
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado"));

        // Enmascarar la API Key secreta
        merchant.setApiKeySecret("sk_********************************");

        return ResponseEntity.ok(merchant);
    }

    @PutMapping("/regenerate-keys")
    @Operation(summary = "Regenerar API Keys", description = "Genera nuevas credenciales y las muestra por única vez. Las antiguas dejarán de funcionar.")
    public ResponseEntity<Merchant> regenerateKeys() {
        // Identificar al usuario
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Merchant merchant = merchantRepository.findByContactEmail(email)
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado"));

        // Generar nueva clave (rotación de credenciales)
        merchant.setApiKeySecret("sk_" + UUID.randomUUID().toString());

        // Guardar en Base de Datos
        Merchant savedMerchant = merchantRepository.save(merchant);

        // Devolver la nueva clave VISIBLE (para que la copie ahora mismo)
        return ResponseEntity.ok(savedMerchant);
    }
}