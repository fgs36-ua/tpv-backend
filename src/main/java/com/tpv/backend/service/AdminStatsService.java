package com.tpv.backend.service;

import com.tpv.backend.dto.AdminChartDataPoint;
import com.tpv.backend.dto.MerchantsChartResponse;
import com.tpv.backend.dto.TicketsChartResponse;
import com.tpv.backend.entity.Ticket.TicketStatus;
import com.tpv.backend.repository.MerchantRepository;
import com.tpv.backend.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AdminStatsService {

    @Autowired
    private MerchantRepository merchantRepository;

    @Autowired
    private TicketRepository ticketRepository;

    // Períodos disponibles para las estadísticas
    public enum StatsPeriod {
        WEEK(7),
        MONTH(30),
        YEAR(365),
        ALL(0);

        private final int days;

        StatsPeriod(int days) {
            this.days = days;
        }

        public int getDays() {
            return days;
        }
    }

    // Obtiene estadísticas de nuevos comercios registrados por día
    public MerchantsChartResponse getMerchantsChartStats(StatsPeriod period) {
        LocalDateTime startDate = calculateStartDate(period);

        List<Object[]> dailyRegistrations = merchantRepository.countDailyRegistrations(startDate);

        // Convertir a mapa para fácil acceso
        Map<LocalDate, Long> registrationsMap = new HashMap<>();
        for (Object[] row : dailyRegistrations) {
            LocalDate date = (LocalDate) row[0];
            Long count = (Long) row[1];
            registrationsMap.put(date, count);
        }

        // Generar lista de fechas para el período
        List<LocalDate> dateRange = generateDateRange(startDate, period);

        // Construir puntos de datos
        List<AdminChartDataPoint> dataPoints = new ArrayList<>();
        long totalNew = 0;

        for (LocalDate date : dateRange) {
            Long count = registrationsMap.getOrDefault(date, 0L);
            dataPoints.add(AdminChartDataPoint.builder()
                    .date(date)
                    .value(count)
                    .build());
            totalNew += count;
        }

        return MerchantsChartResponse.builder()
                .period(period.name())
                .data(dataPoints)
                .totalNewMerchants(totalNew)
                .build();
    }

    // Obtiene estadísticas de tickets abiertos/cerrados por día
    public TicketsChartResponse getTicketsChartStats(StatsPeriod period) {
        LocalDateTime startDate = calculateStartDate(period);

        // Tickets abiertos por día
        List<Object[]> dailyOpened = ticketRepository.countDailyTickets(startDate);

        // Tickets cerrados por día (RESOLVED y CLOSED)
        List<TicketStatus> closedStatuses = List.of(TicketStatus.RESOLVED, TicketStatus.CLOSED);
        List<Object[]> dailyClosed = ticketRepository.countDailyClosedTickets(closedStatuses, startDate);

        // Convertir a mapas
        Map<LocalDate, Long> openedMap = new HashMap<>();
        for (Object[] row : dailyOpened) {
            LocalDate date = (LocalDate) row[0];
            Long count = (Long) row[1];
            openedMap.put(date, count);
        }

        Map<LocalDate, Long> closedMap = new HashMap<>();
        for (Object[] row : dailyClosed) {
            LocalDate date = (LocalDate) row[0];
            Long count = (Long) row[1];
            closedMap.put(date, count);
        }

        // Generar lista de fechas
        List<LocalDate> dateRange = generateDateRange(startDate, period);

        // Construir puntos de datos
        List<TicketsChartResponse.TicketDataPoint> dataPoints = new ArrayList<>();
        long totalOpened = 0;
        long totalClosed = 0;

        for (LocalDate date : dateRange) {
            Long opened = openedMap.getOrDefault(date, 0L);
            Long closed = closedMap.getOrDefault(date, 0L);

            dataPoints.add(TicketsChartResponse.TicketDataPoint.builder()
                    .date(date)
                    .opened(opened)
                    .closed(closed)
                    .build());

            totalOpened += opened;
            totalClosed += closed;
        }

        return TicketsChartResponse.builder()
                .period(period.name())
                .data(dataPoints)
                .totals(TicketsChartResponse.TicketTotals.builder()
                        .totalOpened(totalOpened)
                        .totalClosed(totalClosed)
                        .build())
                .build();
    }

    // Calcula la fecha de inicio según el período
    private LocalDateTime calculateStartDate(StatsPeriod period) {
        if (period == StatsPeriod.ALL) {
            return LocalDateTime.of(2000, 1, 1, 0, 0);
        }
        return LocalDateTime.now().minusDays(period.getDays());
    }

    // Genera un rango de fechas para el período
    private List<LocalDate> generateDateRange(LocalDateTime startDateTime, StatsPeriod period) {
        LocalDate startDate;
        LocalDate endDate = LocalDate.now();

        if (period == StatsPeriod.ALL) {
            startDate = endDate.minusYears(1);
        } else {
            startDate = startDateTime.toLocalDate();
        }

        List<LocalDate> dates = new ArrayList<>();
        LocalDate current = startDate;

        while (!current.isAfter(endDate)) {
            dates.add(current);
            current = current.plusDays(1);
        }

        return dates;
    }
}
