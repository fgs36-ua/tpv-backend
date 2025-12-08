package com.tpv.backend.controller;

import com.tpv.backend.dto.*;
import com.tpv.backend.entity.Merchant;
import com.tpv.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Registro y Login para obtener Tokens")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Registro de Comercio", description = "Crea la solicitud de cuenta. Requiere validación del Admin.")
    public ResponseEntity<Map<String, String>> register(@Valid @RequestBody MerchantRegisterRequest request) {

        Merchant merchant = new Merchant();
        merchant.setFiscalName(request.getFiscalName());
        merchant.setContactEmail(request.getContactEmail());
        merchant.setPasswordHash(request.getPassword());
        merchant.setPhone(request.getPhone());

        authService.registerMerchant(merchant);

        return ResponseEntity.ok(Map.of("message", "Registro completado. Recibirás un email cuando el administrador valide tu cuenta."));
    }

    @PostMapping("/login")
    @Operation(summary = "Login", description = "Devuelve el Token JWT necesario para usar la API.")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Olvidé contraseña", description = "Envía un email con el link de recuperación si el usuario existe.")
    public ResponseEntity<Void> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request.getEmail());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Restablecer contraseña", description = "Usa el token del email para cambiar la contraseña.")
    public ResponseEntity<Void> resetPassword(@RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request.getToken(), request.getNewPassword());
        return ResponseEntity.ok().build();
    }
}