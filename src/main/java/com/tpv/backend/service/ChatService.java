package com.tpv.backend.service;

import com.tpv.backend.dto.MessageRequest;
import com.tpv.backend.entity.Technician;
import com.tpv.backend.entity.Ticket;
import com.tpv.backend.entity.TicketMessage;
import com.tpv.backend.repository.TechnicianRepository;
import com.tpv.backend.repository.TicketMessageRepository;
import com.tpv.backend.repository.TicketRepository;
import com.tpv.backend.utils.AppConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ChatService {

    @Autowired
    private TicketMessageRepository messageRepository;
    @Autowired
    private TicketRepository ticketRepository;
    @Autowired
    private TechnicianRepository technicianRepository;

    // Enviar mensaje
    public TicketMessage sendMessage(MessageRequest request) {
        Ticket ticket = ticketRepository.findById(request.getTicketId())
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.TICKET_NOT_FOUND));

        // No permitir mensajes en tickets cerrados
        if (ticket.getStatus() == Ticket.TicketStatus.CLOSED) {
            throw new RuntimeException(AppConstants.ErrorMessages.TICKET_CLOSED_NO_MESSAGES);
        }

        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        TicketMessage.TicketMessageBuilder messageBuilder = TicketMessage.builder()
                .ticket(ticket)
                .messageBody(request.getContent());

        Optional<Technician> techOpt = technicianRepository.findByEmail(emailLogueado);

        if (techOpt.isPresent()) {
            // Es un técnico
            Technician tech = techOpt.get();

            if (ticket.getTechnician() != null && !ticket.getTechnician().getId().equals(tech.getId())) {
                throw new RuntimeException("ACCESO DENEGADO: Este ticket está asignado a " +
                        ticket.getTechnician().getFullName() + ". Debes delegarlo a tu nombre para poder responder.");
            }

            messageBuilder.senderType(TicketMessage.SenderType.TECHNICIAN);
            messageBuilder.authorTechnician(tech);

        } else {
            // Es un comercio
            if (!ticket.getMerchant().getContactEmail().equals(emailLogueado)) {
                throw new RuntimeException("ACCESO DENEGADO: No tienes permiso para escribir en este ticket.");
            }
            messageBuilder.senderType(TicketMessage.SenderType.MERCHANT);
        }

        TicketMessage savedMessage = messageRepository.save(messageBuilder.build());
        ticket.setUpdatedAt(java.time.LocalDateTime.now()); // Forzar cambio para que JPA haga UPDATE
        ticketRepository.save(ticket);
        return savedMessage;
    }

    // Leer historial
    public Page<TicketMessage> getChatHistory(Long ticketId, Pageable pageable) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.TICKET_NOT_FOUND));

        validarAcceso(ticket);

        return messageRepository.findByTicketId(ticketId, pageable);
    }

    // Devuelve el email del usuario si tiene permiso, o lanza excepción si no.
    private String validarAcceso(Ticket ticket) {
        // Obtenemos el usuario del Token JWT
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String emailUsuario = auth.getName(); // El JwtFilter puso aquí el email

        // Roles especiales: Si es ADMIN dejamos pasar siempre
        boolean esAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(AppConstants.Security.ROLE_ADMIN));

        // Es el Comercio dueño del ticket?
        boolean esDueño = ticket.getMerchant().getContactEmail().equals(emailUsuario);

        // Es el Técnico asignado?
        boolean esTecnicoAsignado = ticket.getTechnician() != null &&
                ticket.getTechnician().getEmail().equals(emailUsuario);

        if (!esDueño && !esTecnicoAsignado && !esAdmin) {
            throw new RuntimeException(AppConstants.ErrorMessages.TICKET_ACCESS_DENIED);
        }

        return emailUsuario;
    }
}