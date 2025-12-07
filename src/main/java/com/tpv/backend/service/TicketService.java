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

import java.util.List;      // <--- FALTABA ESTO
import java.util.Optional;  // <--- FALTABA ESTO

@Service
public class TicketService {

    @Autowired
    private TicketRepository ticketRepository;
    @Autowired
    private MerchantRepository merchantRepository;
    @Autowired
    private TechnicianRepository technicianRepository;

    // --- CREAR TICKET (Con seguridad) ---
    public Ticket createTicket(TicketRequest request) {
        // 1. SEGURIDAD: Identificamos al comercio por su Token, NO por el JSON
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        Merchant merchant = merchantRepository.findByContactEmail(emailLogueado)
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado o token inválido"));

        // 2. Crear el objeto Ticket (Asociado al comercio real del token)
        Ticket ticket = new Ticket();
        ticket.setMerchant(merchant);
        ticket.setSubject(request.getSubject());
        ticket.setDescription(request.getDescription());
        ticket.setStatus(Ticket.TicketStatus.OPEN);

        // Round Robin
        List<Technician> availableTechs = technicianRepository.findByRoleAndIsAvailableTrue(Technician.TechnicianRole.SUPPORT);

        if (!availableTechs.isEmpty()) {
            long totalTickets = ticketRepository.count();
            int index = (int) (totalTickets % availableTechs.size());
            ticket.setTechnician(availableTechs.get(index));
        }

        return ticketRepository.save(ticket);
    }

    // --- NUEVO: LISTAR "MIS TICKETS" ---
    public List<Ticket> getMyTickets() {
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        // A. ¿Es un Técnico?
        Optional<Technician> tech = technicianRepository.findByEmail(emailLogueado);
        if (tech.isPresent()) {
            return ticketRepository.findByTechnicianId(tech.get().getId());
        }

        // B. ¿Es un Comercio?
        Optional<Merchant> merchant = merchantRepository.findByContactEmail(emailLogueado);
        if (merchant.isPresent()) {
            return ticketRepository.findByMerchantId(merchant.get().getId());
        }

        throw new RuntimeException("Usuario no reconocido");
    }

    // --- NUEVO: DELEGAR TICKET ---
    public Ticket reassignTicket(Long ticketId, Integer newTechnicianId) {
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        // Seguridad: Solo el técnico asignado puede delegar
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
        // 1. Obtener usuario logueado
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        // 2. Seguridad: Solo el técnico asignado (o Admin) puede cambiar estados
        boolean esAdmin = SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean esMiTicket = ticket.getTechnician() != null &&
                ticket.getTechnician().getEmail().equals(emailLogueado);

        if (!esMiTicket && !esAdmin) {
            throw new RuntimeException("No tienes permiso para gestionar este ticket.");
        }

        // 3. Cambiar estado
        try {
            Ticket.TicketStatus status = Ticket.TicketStatus.valueOf(newStatusStr.toUpperCase());
            ticket.setStatus(status);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Estado inválido");
        }

        return ticketRepository.save(ticket);
    }
}