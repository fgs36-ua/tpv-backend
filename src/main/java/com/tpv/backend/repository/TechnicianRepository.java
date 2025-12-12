package com.tpv.backend.repository;

import com.tpv.backend.entity.Technician;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TechnicianRepository extends JpaRepository<Technician, Integer> {
    Optional<Technician> findByEmail(String email);

    List<Technician> findByRoleAndIsAvailableTrue(Technician.TechnicianRole role);

    List<Technician> findByRole(Technician.TechnicianRole role);

    Page<Technician> findByRoleAndActiveTrue(Technician.TechnicianRole role, Pageable pageable);
}