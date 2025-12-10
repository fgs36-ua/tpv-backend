package com.tpv.backend.controller;

import com.tpv.backend.entity.Technician;
import com.tpv.backend.repository.TechnicianRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/technicians")
@Tag(name = "Directorio de Técnicos", description = "Consultas operativas para el equipo de soporte")
public class TechnicianController {

    @Autowired
    private TechnicianRepository technicianRepository;

    @GetMapping
    @Operation(summary = "Listar Compañeros Activos", description = "Devuelve una lista de técnicos activos para poder asignarles o delegarles tickets.")
    public ResponseEntity<List<Technician>> getActiveTechnicians() {
        // Solo devolvemos los que NO han sido borrados/despedidos
        return ResponseEntity.ok(technicianRepository.findByActiveTrue());
    }
}