package com.tpv.backend.controller;

import com.tpv.backend.dto.ChangePasswordRequest;
import com.tpv.backend.entity.Merchant;
import com.tpv.backend.repository.MerchantRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.tpv.backend.dto.MerchantUpdateRequest;
import jakarta.validation.Valid;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/merchants")
@Tag(name = "Gestión de Comercios", description = "Operaciones del propio comercio")
public class MerchantController {

    @Autowired
    private MerchantRepository merchantRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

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

    @PutMapping("/me")
    @Operation(summary = "Editar Mis Datos", description = "Permite al comercio modificar su información básica (Nombre, Email, Teléfono).")
    public ResponseEntity<Merchant> updateMyProfile(@Valid @RequestBody MerchantUpdateRequest request) {
        // Identificar al usuario logueado
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        Merchant merchant = merchantRepository.findByContactEmail(emailLogueado)
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado"));

        // Validación extra: Si cambia el email, verificar que no esté cogido
        if (!merchant.getContactEmail().equals(request.getContactEmail()) &&
                merchantRepository.findByContactEmail(request.getContactEmail()).isPresent()) {
            throw new RuntimeException("Ese email ya está registrado por otro usuario.");
        }

        // Actualizar datos
        merchant.setFiscalName(request.getFiscalName());
        merchant.setContactEmail(request.getContactEmail());
        merchant.setPhone(request.getPhone());

        // Guardar
        Merchant updatedMerchant = merchantRepository.save(merchant);

        // Seguridad: Ocultar clave secreta en la respuesta
        updatedMerchant.setApiKeySecret("sk_********************************");

        return ResponseEntity.ok(updatedMerchant);
    }

    @PutMapping("/me/password")
    @Operation(summary = "Cambiar Contraseña", description = "Requiere la contraseña actual para establecer una nueva.")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        // Obtener usuario logueado
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Merchant merchant = merchantRepository.findByContactEmail(email)
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado"));

        // Verificar la contraseña actual
        if (!passwordEncoder.matches(request.getOldPassword(), merchant.getPasswordHash())) {
            throw new RuntimeException("La contraseña actual es incorrecta.");
        }

        // Encriptar y guardar la nueva
        merchant.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        merchantRepository.save(merchant);

        return ResponseEntity.ok().build();
    }
}