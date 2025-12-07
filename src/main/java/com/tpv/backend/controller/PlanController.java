package com.tpv.backend.controller;

import com.tpv.backend.entity.Plan;
import com.tpv.backend.repository.PlanRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/plans")
@Tag(name = "Planes de Suscripción", description = "Información pública para la Web Escaparate")
public class PlanController {

    @Autowired
    private PlanRepository planRepository;

    @GetMapping
    @Operation(summary = "Listar Planes", description = "Devuelve todos los planes de precios disponibles.")
    public ResponseEntity<List<Plan>> getAllPlans() {
        return ResponseEntity.ok(planRepository.findAll());
    }
}