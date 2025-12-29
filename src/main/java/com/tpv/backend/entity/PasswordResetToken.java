package com.tpv.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "password_reset_tokens")
public class PasswordResetToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String token;
    private String email;

    @Enumerated(EnumType.STRING)
    private UserType userType;

    private LocalDateTime expiryDate;

    public enum UserType { MERCHANT, TECHNICIAN }
}