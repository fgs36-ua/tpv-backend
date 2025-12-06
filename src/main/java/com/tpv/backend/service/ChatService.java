package com.tpv.backend.service;

import com.tpv.backend.dto.MessageRequest;
import com.tpv.backend.entity.Ticket;
import com.tpv.backend.entity.TicketMessage;
import com.tpv.backend.repository.TicketMessageRepository;
import com.tpv.backend.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    @Autowired
    private TicketMessageRepository messageRepository;
    @Autowired
    private TicketRepository ticketRepository;

    // Enviar un mensaje nuevo
    public TicketMessage sendMessage(MessageRequest request) {
        Ticket ticket = ticketRepository.findById(request.getTicketId())
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        TicketMessage message = new TicketMessage();
        message.setTicket(ticket);
        message.setMessageBody(request.getContent());

        // Convertimos el String del JSON al ENUM
        try {
            message.setSenderType(TicketMessage.SenderType.valueOf(request.getSenderType().toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Tipo de emisor inválido. Usa 'MERCHANT' o 'TECHNICIAN'");
        }

        return messageRepository.save(message);
    }

    // Leer la conversación completa
    public List<TicketMessage> getChatHistory(Long ticketId) {
        return messageRepository.findByTicketIdOrderByCreatedAtAsc(ticketId);
    }
}