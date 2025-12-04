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

import java.util.List;

@Service
public class TicketService {

    @Autowired
    private TicketRepository ticketRepository;
    @Autowired
    private MerchantRepository merchantRepository;
    @Autowired
    private TechnicianRepository technicianRepository;

    public Ticket createTicket(TicketRequest request) {
        // 1. Validar que el comercio existe
        Merchant merchant = merchantRepository.findById(request.getMerchantId())
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado"));

        // 2. Crear el objeto Ticket
        Ticket ticket = new Ticket();
        ticket.setMerchant(merchant);
        ticket.setSubject(request.getSubject());
        ticket.setDescription(request.getDescription());
        ticket.setStatus(Ticket.TicketStatus.OPEN);

        // 3. ASIGNACIÓN AUTOMÁTICA (Round Robin)
        // Buscamos solo a los técnicos que están "Available" (No vacaciones)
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
}