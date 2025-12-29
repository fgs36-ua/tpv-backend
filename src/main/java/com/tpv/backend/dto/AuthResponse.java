package com.tpv.backend.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String role;     // "MERCHANT", "ADMIN" o "SUPPORT"
    private Integer userId;  // ID del usuario
}