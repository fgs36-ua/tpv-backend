package com.tpv.backend.service;

import com.tpv.backend.dto.RatingRequest;
import com.tpv.backend.dto.RatingResponse;
import com.tpv.backend.dto.TechnicianRatingStatsResponse;
import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.Technician;
import com.tpv.backend.entity.TechnicianRating;
import com.tpv.backend.entity.Ticket;
import com.tpv.backend.repository.MerchantRepository;
import com.tpv.backend.repository.TechnicianRatingRepository;
import com.tpv.backend.repository.TechnicianRepository;
import com.tpv.backend.repository.TicketRepository;
import com.tpv.backend.utils.AppConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TechnicianRatingService {

    @Autowired
    private TechnicianRatingRepository ratingRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private MerchantRepository merchantRepository;

    @Autowired
    private TechnicianRepository technicianRepository;

    // Crear una valoración para un ticket cerrado.
    public TechnicianRating createRating(RatingRequest request) {
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        // Verificar que es un comercio
        Merchant merchant = merchantRepository.findByContactEmail(emailLogueado)
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.MERCHANT_NOT_FOUND));

        // Obtener el ticket
        Ticket ticket = ticketRepository.findById(request.getTicketId())
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.TICKET_NOT_FOUND));

        // Verificar que el comercio es el propietario del ticket
        if (!ticket.getMerchant().getId().equals(merchant.getId())) {
            throw new RuntimeException(AppConstants.ErrorMessages.TICKET_ACCESS_DENIED);
        }

        // Verificar que el ticket está cerrado
        if (ticket.getStatus() != Ticket.TicketStatus.CLOSED) {
            throw new RuntimeException(AppConstants.ErrorMessages.RATING_TICKET_NOT_CLOSED);
        }

        // Verificar que el ticket tiene un técnico asignado
        if (ticket.getTechnician() == null) {
            throw new RuntimeException(AppConstants.ErrorMessages.RATING_NO_TECHNICIAN);
        }

        // Verificar que no existe ya una valoración para este ticket
        if (ratingRepository.existsByTicketId(request.getTicketId())) {
            throw new RuntimeException(AppConstants.ErrorMessages.RATING_ALREADY_EXISTS);
        }

        // Crear la valoración
        TechnicianRating rating = TechnicianRating.builder()
                .ticket(ticket)
                .technician(ticket.getTechnician())
                .merchant(merchant)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();

        return ratingRepository.save(rating);
    }

    // Obtener las valoraciones del técnico logueado (mis valoraciones)
    public TechnicianRatingStatsResponse getMyRatings(Pageable pageable) {
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        Technician technician = technicianRepository.findByEmail(emailLogueado)
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.TECHNICIAN_NOT_FOUND));

        return getRatingsByTechnicianId(technician.getId(), pageable);
    }

    // Obtener las valoraciones de un técnico por su ID
    public TechnicianRatingStatsResponse getRatingsByTechnicianId(Integer technicianId, Pageable pageable) {
        Technician technician = technicianRepository.findById(technicianId)
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.TECHNICIAN_NOT_FOUND));

        Page<TechnicianRating> ratingsPage = ratingRepository.findByTechnicianId(technicianId, pageable);
        Double average = ratingRepository.getAverageRatingByTechnicianId(technicianId);
        long total = ratingRepository.countByTechnicianId(technicianId);

        List<RatingResponse> ratingResponses = ratingsPage.getContent().stream()
                .map(this::toRatingResponse)
                .collect(Collectors.toList());

        return TechnicianRatingStatsResponse.builder()
                .technicianId(technician.getId())
                .technicianName(technician.getFullName())
                .averageRating(average != null ? Math.round(average * 10.0) / 10.0 : null)
                .totalRatings(total)
                .ratings(ratingResponses)
                .build();
    }

    // Verificar si existe una valoración para un ticket específico
    public Optional<RatingResponse> getRatingByTicketId(Long ticketId) {
        return ratingRepository.findByTicketId(ticketId)
                .map(this::toRatingResponse);
    }

    // Verificar si un ticket ya fue valorado
    public boolean isTicketRated(Long ticketId) {
        return ratingRepository.existsByTicketId(ticketId);
    }

    //Convertir entidad a DTO de respuesta
    private RatingResponse toRatingResponse(TechnicianRating rating) {
        return RatingResponse.builder()
                .id(rating.getId())
                .ticketId(rating.getTicket().getId())
                .ticketSubject(rating.getTicket().getSubject())
                .merchantName(rating.getMerchant().getFiscalName())
                .rating(rating.getRating())
                .comment(rating.getComment())
                .createdAt(rating.getCreatedAt())
                .build();
    }
}
