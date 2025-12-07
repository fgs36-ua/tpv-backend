package com.tpv.backend.repository;

import com.tpv.backend.entity.Plan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PlanRepository extends JpaRepository<Plan, Integer> {
    Optional<Plan> findByName(Plan.PlanType name);
}