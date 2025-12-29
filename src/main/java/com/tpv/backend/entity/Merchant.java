package com.tpv.backend.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "merchants")
public class Merchant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "fiscal_name", nullable = false)
    private String fiscalName;

    @Column(name = "contact_email", unique = true, nullable = false)
    private String contactEmail;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    private String phone;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Column(name = "api_key_secret", unique = true)
    private String apiKeySecret;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    private MerchantStatus status = MerchantStatus.PENDING;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "plan_id")
    private Plan plan;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum MerchantStatus {
        PENDING, ACTIVE, BLOCKED
    }
}