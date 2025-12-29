package com.tpv.backend.service;

import com.tpv.backend.dto.TechnicianUpdateRequest;
import com.tpv.backend.entity.Technician;
import com.tpv.backend.repository.TechnicianRepository;
import com.tpv.backend.utils.AppConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class TechnicianService {

    @Autowired
    private TechnicianRepository technicianRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Page<Technician> getActiveSupportTechnicians(Pageable pageable) {
        return technicianRepository.findByRoleAndActiveTrue(Technician.TechnicianRole.SUPPORT, pageable);
    }

    public Technician getTechnicianByEmail(String email) {
        return technicianRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Técnico no encontrado"));
    }

    public Technician updateMyProfile(String emailLogueado, TechnicianUpdateRequest request) {
        Technician tech = getTechnicianByEmail(emailLogueado);

        // Si cambia el email, verificar que no esté ocupado
        if (!tech.getEmail().equals(request.getEmail()) &&
                technicianRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException(AppConstants.ErrorMessages.EMAIL_ALREADY_EXISTS);
        }

        tech.setFullName(request.getFullName());
        tech.setEmail(request.getEmail());

        return technicianRepository.save(tech);
    }

    public Page<Technician> getAllTechnicians(Pageable pageable) {
        return technicianRepository.findAll(pageable);
    }

    public Technician createTechnician(Technician tech) {
        if (technicianRepository.findByEmail(tech.getEmail()).isPresent()) {
            throw new RuntimeException("El email '" + tech.getEmail() + "' ya está registrado por otro técnico.");
        }
        if (tech.getRole() == null) {
            tech.setRole(Technician.TechnicianRole.SUPPORT);
        }
        tech.setPasswordHash(passwordEncoder.encode(tech.getPasswordHash()));
        return technicianRepository.save(tech);
    }

    public void deactivateTechnician(Integer id) {
        Technician tech = technicianRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Técnico no encontrado"));

        tech.setActive(false);
        tech.setAvailable(false);
        technicianRepository.save(tech);
    }

    public Technician updateTechnicianByAdmin(Integer id, Technician techDetails) {
        Technician tech = technicianRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Técnico no encontrado"));

        if (techDetails.getEmail() != null &&
                !tech.getEmail().equals(techDetails.getEmail()) &&
                technicianRepository.findByEmail(techDetails.getEmail()).isPresent()) {

            throw new RuntimeException("El email '" + techDetails.getEmail() + "' ya está registrado por otro técnico.");
        }

        tech.setFullName(techDetails.getFullName());
        tech.setEmail(techDetails.getEmail());
        tech.setAvailable(techDetails.isAvailable());
        tech.setActive(techDetails.isActive());

        if (techDetails.getRole() != null) {
            tech.setRole(techDetails.getRole());
        }

        if (techDetails.getPasswordHash() != null && !techDetails.getPasswordHash().isBlank()) {
            tech.setPasswordHash(passwordEncoder.encode(techDetails.getPasswordHash()));
        }

        return technicianRepository.save(tech);
    }

    public long countTechnicians() {
        return technicianRepository.count();
    }
}