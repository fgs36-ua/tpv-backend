package com.tpv.backend.service;

import com.tpv.backend.dto.TicketRequest;
import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.Technician;
import com.tpv.backend.entity.Ticket;
import com.tpv.backend.repository.MerchantRepository;
import com.tpv.backend.repository.TechnicianRepository;
import com.tpv.backend.repository.TicketRepository;
import com.tpv.backend.utils.AppConstants;
import com.tpv.backend.utils.EmailComposer;
import com.tpv.backend.utils.EmailMessage;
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
    @Autowired
    private EmailService emailService;
    @Autowired
    private EmailComposer emailComposer;

    // Crear ticket
    public Ticket createTicket(TicketRequest request) {
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        Merchant merchant = merchantRepository.findByContactEmail(emailLogueado)
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.MERCHANT_NOT_FOUND));

        Ticket.TicketBuilder ticketBuilder = Ticket.builder()
                .merchant(merchant)
                .subject(request.getSubject())
                .description(request.getDescription())
                .status(Ticket.TicketStatus.OPEN);

        // Round Robin
        List<Technician> availableTechs = technicianRepository.findByRoleAndIsAvailableTrue(Technician.TechnicianRole.SUPPORT);

        Technician assignedTech = null;
        if (!availableTechs.isEmpty()) {
            long totalTickets = ticketRepository.count();
            int index = (int) (totalTickets % availableTechs.size());
            assignedTech = availableTechs.get(index);
            ticketBuilder.technician(assignedTech);
        }

        Ticket savedTicket = ticketRepository.save(ticketBuilder.build());

        // Notificar al técnico asignado por email
        if (assignedTech != null) {
            EmailMessage email = emailComposer.buildNewTicketAssigned(
                    assignedTech.getFullName(),
                    merchant.getFiscalName(),
                    request.getSubject(),
                    savedTicket.getId()
            );
            emailService.sendEmail(assignedTech.getEmail(), email.getSubject(), email.getBody());
        }

        return savedTicket;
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

        throw new RuntimeException(AppConstants.ErrorMessages.UNKNOWN_USER);
    }

    // Delegar ticket
    public Ticket reassignTicket(Long ticketId, Integer newTechnicianId) {
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.TICKET_NOT_FOUND));

        // No se puede delegar un ticket cerrado
        if (ticket.getStatus() == Ticket.TicketStatus.CLOSED) {
            throw new RuntimeException(AppConstants.ErrorMessages.TICKET_CLOSED_NO_DELEGATE);
        }

        // Solo el técnico asignado puede delegar
        Technician currentTech = ticket.getTechnician();
        boolean esElAsignado = currentTech != null && currentTech.getEmail().equals(emailLogueado);

        if (!esElAsignado) {
            throw new RuntimeException(AppConstants.ErrorMessages.TICKET_DELEGATION_ERROR);
        }

        Technician newTech = technicianRepository.findById(newTechnicianId)
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.TECHNICIAN_NOT_FOUND));

        ticket.setTechnician(newTech);
        Ticket savedTicket = ticketRepository.save(ticket);

        // Notificar al nuevo técnico por email
        EmailMessage email = emailComposer.buildTicketDelegated(
                newTech.getFullName(),
                currentTech.getFullName(),
                ticket.getMerchant().getFiscalName(),
                ticket.getSubject(),
                ticket.getId()
        );
        emailService.sendEmail(newTech.getEmail(), email.getSubject(), email.getBody());

        return savedTicket;
    }

    public Ticket updateStatus(Long ticketId, String newStatusStr) {
        // Obtener usuario logueado
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.TICKET_NOT_FOUND));

        // Solo el técnico asignado (o Admin) puede cambiar estados
        boolean esAdmin = SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().stream().anyMatch(a -> a.getAuthority().equals(AppConstants.Security.ROLE_ADMIN));

        boolean esMiTicket = ticket.getTechnician() != null &&
                ticket.getTechnician().getEmail().equals(emailLogueado);

        if (!esMiTicket && !esAdmin) {
            throw new RuntimeException(AppConstants.ErrorMessages.TICKET_ACCESS_DENIED);
        }

        // No permitir cambiar estado de tickets cerrados
        if (ticket.getStatus() == Ticket.TicketStatus.CLOSED) {
            throw new RuntimeException(AppConstants.ErrorMessages.TICKET_CLOSED_NO_REOPEN);
        }

        // Cambiar estado
        try {
            Ticket.TicketStatus status = Ticket.TicketStatus.valueOf(newStatusStr.toUpperCase());
            ticket.setStatus(status);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException(AppConstants.ErrorMessages.STATUS_INVALID);
        }

        return ticketRepository.save(ticket);
    }
}