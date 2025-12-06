package com.tpv.backend.service;

import com.tpv.backend.dto.TicketRequest;
import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.Technician;
import com.tpv.backend.entity.Ticket;
import com.tpv.backend.repository.MerchantRepository;
import com.tpv.backend.repository.TechnicianRepository;
import com.tpv.backend.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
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
<<<<<<< HEAD
        // 1. Validar que el comercio existe
        Merchant merchant = merchantRepository.findById(request.getMerchantId())
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado"));

        // 2. Crear el objeto Ticket
=======
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        Merchant merchant = merchantRepository.findByContactEmail(emailLogueado)
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado o token inválido"));

>>>>>>> 14a37e6 (transaccion por id y tickets)
        Ticket ticket = new Ticket();
        ticket.setMerchant(merchant);
        ticket.setSubject(request.getSubject());
        ticket.setDescription(request.getDescription());
        ticket.setStatus(Ticket.TicketStatus.OPEN);

<<<<<<< HEAD
        // 3. ASIGNACIÓN AUTOMÁTICA (Round Robin)
        // Buscamos solo a los técnicos que están "Available" (No vacaciones)
=======
        // Round Robin
>>>>>>> 14a37e6 (transaccion por id y tickets)
        List<Technician> availableTechs = technicianRepository.findByIsAvailableTrue();
        if (!availableTechs.isEmpty()) {
            // Truco matemático para rotar: (TotalTickets % NumTécnicos) = Índice del técnico
            long totalTickets = ticketRepository.count();
            int index = (int) (totalTickets % availableTechs.size());

            Technician selectedTech = availableTechs.get(index);
            ticket.setTechnician(selectedTech);
        }
        // Si no hay técnicos, el campo se queda en null (Sin asignar)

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
}