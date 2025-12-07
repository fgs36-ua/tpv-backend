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
        // 1. Identificar al usuario
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Merchant merchant = merchantRepository.findByContactEmail(email)
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado"));

        // 2. ENMASCARAR LA CLAVE SECRETA (Seguridad: Show Once)
        // Al modificar el objeto aquí, NO se guarda en la BD, solo se cambia en el JSON de respuesta.
        merchant.setApiKeySecret("sk_********************************");

        return ResponseEntity.ok(merchant);
    }

    @PutMapping("/regenerate-keys")
    @Operation(summary = "Regenerar API Keys", description = "Genera nuevas credenciales y las muestra por única vez. Las antiguas dejarán de funcionar.")
    public ResponseEntity<Merchant> regenerateKeys() {
        // 1. Identificar al usuario
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Merchant merchant = merchantRepository.findByContactEmail(email)
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado"));

        // 2. Generar nuevas claves (rotación de credenciales)
        merchant.setApiKeyPublic("pk_" + UUID.randomUUID().toString().substring(0, 8));
        merchant.setApiKeySecret("sk_" + UUID.randomUUID().toString());

        // 3. Guardar en Base de Datos (Aquí sí actualizamos la BD)
        Merchant savedMerchant = merchantRepository.save(merchant);

        // 4. Devolver las nuevas claves VISIBLES (para que las copie ahora mismo)
        return ResponseEntity.ok(savedMerchant);
    }
}