package com.tpv.backend.repository;

import com.tpv.backend.entity.Technician;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TechnicianRepository extends JpaRepository<Technician, Integer> {
    Optional<Technician> findByEmail(String email);

    // Buscar técnicos disponibles para el Round Robin
    List<Technician> findByIsAvailableTrue();
}