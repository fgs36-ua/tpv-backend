package com.tpv.backend.service;

import com.tpv.backend.dto.ChartDataPoint;
import com.tpv.backend.dto.ChartStatsResponse;
import com.tpv.backend.dto.StatusDistributionResponse;
import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.Transaction.TransactionStatus;
import com.tpv.backend.repository.MerchantRepository;
import com.tpv.backend.repository.RefundRepository;
import com.tpv.backend.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TransactionStatsService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private RefundRepository refundRepository;

    @Autowired
    private MerchantRepository merchantRepository;

    // Períodos disponibles para las estadísticas
    public enum StatsPeriod {
        WEEK(7),
        MONTH(30),
        YEAR(365),
        ALL(0); // 0 significa sin límite

        private final int days;

        StatsPeriod(int days) {
            this.days = days;
        }

        public int getDays() {
            return days;
        }
    }

    // Obtiene estadísticas para gráfica de líneas (ingresos por día)
    public ChartStatsResponse getChartStats(Integer merchantId, StatsPeriod period) {
        validateMerchantAccess(merchantId);

        LocalDateTime startDate = calculateStartDate(period);

        // Estados que generaron ingresos
        List<TransactionStatus> incomeStatuses = List.of(
                TransactionStatus.COMPLETED,
                TransactionStatus.REFUNDED,
                TransactionStatus.PARTIALLY_REFUNDED
        );

        // Obtener ingresos agrupados por día
        List<Object[]> dailyIncome = transactionRepository.findDailyIncomeByMerchant(
                merchantId, incomeStatuses, startDate);

        // Obtener reembolsos agrupados por día
        List<Object[]> dailyRefunds = refundRepository.findDailyRefundsByMerchant(merchantId, startDate);

        // Convertir a mapas para fácil acceso
        Map<LocalDate, BigDecimal> incomeMap = new HashMap<>();
        for (Object[] row : dailyIncome) {
            LocalDate date = (LocalDate) row[0];
            BigDecimal amount = (BigDecimal) row[1];
            incomeMap.put(date, amount);
        }

        Map<LocalDate, BigDecimal> refundsMap = new HashMap<>();
        for (Object[] row : dailyRefunds) {
            LocalDate date = (LocalDate) row[0];
            BigDecimal amount = (BigDecimal) row[1];
            refundsMap.put(date, amount);
        }

        // Generar lista de fechas para el período
        List<LocalDate> dateRange = generateDateRange(startDate, period);

        // Construir puntos de datos
        List<ChartDataPoint> dataPoints = new ArrayList<>();
        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalRefunds = BigDecimal.ZERO;
        long transactionCount = 0;

        for (LocalDate date : dateRange) {
            BigDecimal income = incomeMap.getOrDefault(date, BigDecimal.ZERO);
            BigDecimal refunds = refundsMap.getOrDefault(date, BigDecimal.ZERO);
            BigDecimal netIncome = income.subtract(refunds);

            dataPoints.add(ChartDataPoint.builder()
                    .date(date)
                    .income(income)
                    .refunds(refunds)
                    .netIncome(netIncome)
                    .build());

            totalIncome = totalIncome.add(income);
            totalRefunds = totalRefunds.add(refunds);
            if (income.compareTo(BigDecimal.ZERO) > 0) {
                transactionCount++;
            }
        }

        return ChartStatsResponse.builder()
                .period(period.name())
                .data(dataPoints)
                .totals(ChartStatsResponse.ChartTotals.builder()
                        .totalIncome(totalIncome)
                        .totalRefunds(totalRefunds)
                        .netIncome(totalIncome.subtract(totalRefunds))
                        .transactionCount(transactionCount)
                        .build())
                .build();
    }

    // Obtiene distribución de estados para gráfica de tarta
    public StatusDistributionResponse getStatusDistribution(Integer merchantId, StatsPeriod period) {
        validateMerchantAccess(merchantId);

        LocalDateTime startDate = calculateStartDate(period);

        List<Object[]> distribution = transactionRepository.findStatusDistributionByMerchant(merchantId, startDate);

        Map<String, StatusDistributionResponse.StatusCount> statusMap = new LinkedHashMap<>();

        // Inicializar todos los estados con 0
        for (TransactionStatus status : TransactionStatus.values()) {
            statusMap.put(status.name(), StatusDistributionResponse.StatusCount.builder()
                    .count(0L)
                    .amount(BigDecimal.ZERO)
                    .build());
        }

        // Rellenar con datos reales
        long total = 0;
        for (Object[] row : distribution) {
            TransactionStatus status = (TransactionStatus) row[0];
            Long count = (Long) row[1];
            BigDecimal amount = (BigDecimal) row[2];

            if (amount == null) {
                amount = BigDecimal.ZERO;
            }

            statusMap.put(status.name(), StatusDistributionResponse.StatusCount.builder()
                    .count(count)
                    .amount(amount)
                    .build());

            total += count;
        }

        return StatusDistributionResponse.builder()
                .period(period.name())
                .distribution(statusMap)
                .total(total)
                .build();
    }

    // Calcula la fecha de inicio según el período
    private LocalDateTime calculateStartDate(StatsPeriod period) {
        if (period == StatsPeriod.ALL) {
            // Fecha muy antigua para obtener todo
            return LocalDateTime.of(2000, 1, 1, 0, 0);
        }
        return LocalDateTime.now().minusDays(period.getDays());
    }

    // Genera un rango de fechas para el período
    private List<LocalDate> generateDateRange(LocalDateTime startDateTime, StatsPeriod period) {
        LocalDate startDate;
        LocalDate endDate = LocalDate.now();

        if (period == StatsPeriod.ALL) {
            // Para ALL, empezamos desde hace 1 año para no tener demasiados puntos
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

    // Valida que el usuario tenga acceso al comercio solicitado
    private void validateMerchantAccess(Integer merchantId) {
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        Merchant merchantLogueado = merchantRepository.findByContactEmail(emailLogueado)
                .orElseThrow(() -> new RuntimeException("Usuario no identificado"));

        if (!merchantLogueado.getId().equals(merchantId)) {
            throw new RuntimeException("ACCESO DENEGADO: No puedes ver estadísticas de otro comercio.");
        }
    }
}
