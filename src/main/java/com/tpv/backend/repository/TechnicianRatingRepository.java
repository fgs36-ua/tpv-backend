package com.tpv.backend.repository;

import com.tpv.backend.entity.TechnicianRating;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TechnicianRatingRepository extends JpaRepository<TechnicianRating, Long> {

    // Buscar valoración por ticket
    Optional<TechnicianRating> findByTicketId(Long ticketId);

    // Verificar si ya existe valoración para un ticket
    boolean existsByTicketId(Long ticketId);

    // Obtener valoraciones de un técnico (paginado)
    Page<TechnicianRating> findByTechnicianId(Integer technicianId, Pageable pageable);

    // Calcular promedio de valoraciones de un técnico
    @Query("SELECT AVG(r.rating) FROM TechnicianRating r WHERE r.technician.id = :technicianId")
    Double getAverageRatingByTechnicianId(@Param("technicianId") Integer technicianId);

    // Contar total de valoraciones de un técnico
    long countByTechnicianId(Integer technicianId);
}
