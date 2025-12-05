package com.tpv.backend.service;

import com.tpv.backend.dto.MessageRequest;
import com.tpv.backend.entity.Ticket;
import com.tpv.backend.entity.TicketMessage;
import com.tpv.backend.repository.TicketMessageRepository;
import com.tpv.backend.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    @Autowired
    private TicketMessageRepository messageRepository;
    @Autowired
    private TicketRepository ticketRepository;

    // --- Enviar mensaje (Con seguridad y auto-detección de remitente) ---
    public TicketMessage sendMessage(MessageRequest request) {
        Ticket ticket = ticketRepository.findById(request.getTicketId())
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        // 1. SEGURIDAD: Validamos que quien llama tiene derecho a tocar este ticket
        String emailLogueado = validarAcceso(ticket);

        TicketMessage message = new TicketMessage();
        message.setTicket(ticket);
        message.setMessageBody(request.getContent());

        // 2. AUTO-DETECTAR REMITENTE (Evita suplantación)
        // Ignoramos el JSON y miramos quién es el usuario realmente
        if (ticket.getMerchant().getContactEmail().equals(emailLogueado)) {
            message.setSenderType(TicketMessage.SenderType.MERCHANT);
        } else {
            // Si no es el comercio, asumimos que es el técnico (ya pasó la validación de acceso)
            message.setSenderType(TicketMessage.SenderType.TECHNICIAN);
        }

        return messageRepository.save(message);
    }

    // --- Leer historial (Con seguridad) ---
    public List<TicketMessage> getChatHistory(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        // 1. SEGURIDAD: Si no es tuyo, no lo ves
        validarAcceso(ticket);

        return messageRepository.findByTicketIdOrderByCreatedAtAsc(ticketId);
    }

    // --- MÉTODO PRIVADO DE VALIDACIÓN ---
    // Devuelve el email del usuario si tiene permiso, o lanza excepción si no.
    private String validarAcceso(Ticket ticket) {
        // Obtenemos el usuario del Token JWT (gracias a JwtFilter)
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String emailUsuario = auth.getName(); // El JwtFilter puso aquí el email

        // Roles especiales: Si es ADMIN dejamos pasar siempre (opcional)
        boolean esAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        // Regla 1: Es el Comercio dueño del ticket?
        boolean esDueño = ticket.getMerchant().getContactEmail().equals(emailUsuario);

        // Regla 2: Es el Técnico asignado?
        boolean esTecnicoAsignado = ticket.getTechnician() != null &&
                ticket.getTechnician().getEmail().equals(emailUsuario);

        if (!esDueño && !esTecnicoAsignado && !esAdmin) {
            throw new RuntimeException("ACCESO DENEGADO: No tienes permiso para ver este ticket.");
        }

        return emailUsuario;
    }
}