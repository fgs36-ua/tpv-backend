package com.tpv.backend.service;

import com.tpv.backend.dto.TicketRequest;
import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.Technician;
import com.tpv.backend.entity.Ticket;
import com.tpv.backend.repository.MerchantRepository;
import com.tpv.backend.repository.TechnicianRepository;
import com.tpv.backend.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
@Service
public class TicketService {

    @Autowired
    private TicketRepository ticketRepository;
    @Autowired
    private MerchantRepository merchantRepository;
    @Autowired
    private TechnicianRepository technicianRepository;

    // Crear ticket
    public Ticket createTicket(TicketRequest request) {
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        Merchant merchant = merchantRepository.findByContactEmail(emailLogueado)
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado o token inválido"));

        Ticket.TicketBuilder ticketBuilder = Ticket.builder()
                .merchant(merchant)
                .subject(request.getSubject())
                .description(request.getDescription())
                .status(Ticket.TicketStatus.OPEN);

        // Round Robin
        List<Technician> availableTechs = technicianRepository.findByRoleAndIsAvailableTrue(Technician.TechnicianRole.SUPPORT);

        if (!availableTechs.isEmpty()) {
            long totalTickets = ticketRepository.count();
            int index = (int) (totalTickets % availableTechs.size());
            ticketBuilder.technician(availableTechs.get(index));
        }

        return ticketRepository.save(ticketBuilder.build());
    }

    // Listar tickets
    public Page<Ticket> getMyTickets(Pageable pageable) {
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        // Tecnico
        Optional<Technician> tech = technicianRepository.findByEmail(emailLogueado);
        if (tech.isPresent()) {
            return ticketRepository.findByTechnicianId(tech.get().getId(), pageable);
        }

        // Comercio
        Optional<Merchant> merchant = merchantRepository.findByContactEmail(emailLogueado);
        if (merchant.isPresent()) {
            return ticketRepository.findByMerchantId(merchant.get().getId(), pageable);
        }

        throw new RuntimeException("Usuario no reconocido");
    }

    // Delegar ticket
    public Ticket reassignTicket(Long ticketId, Integer newTechnicianId) {
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        // Solo el técnico asignado puede delegar
        boolean esElAsignado = ticket.getTechnician() != null && ticket.getTechnician().getEmail().equals(emailLogueado);

        if (!esElAsignado) {
            throw new RuntimeException("No puedes delegar un ticket que no es tuyo.");
        }

        Technician newTech = technicianRepository.findById(newTechnicianId)
                .orElseThrow(() -> new RuntimeException("El técnico destino no existe"));

        ticket.setTechnician(newTech);
        return ticketRepository.save(ticket);
    }

    public Ticket updateStatus(Long ticketId, String newStatusStr) {
        // Obtener usuario logueado
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        // Solo el técnico asignado (o Admin) puede cambiar estados
        boolean esAdmin = SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean esMiTicket = ticket.getTechnician() != null &&
                ticket.getTechnician().getEmail().equals(emailLogueado);

        if (!esMiTicket && !esAdmin) {
            throw new RuntimeException("No tienes permiso para gestionar este ticket.");
        }

        // Cambiar estado
        try {
            Ticket.TicketStatus status = Ticket.TicketStatus.valueOf(newStatusStr.toUpperCase());
            ticket.setStatus(status);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Estado inválido");
        }

        return ticketRepository.save(ticket);
    }
}