package com.tpv.backend.service;

import com.tpv.backend.entity.Merchant.MerchantStatus;
import com.tpv.backend.repository.MerchantRepository;
import com.tpv.backend.repository.TicketRepository;
import com.tpv.backend.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AdminService {

    @Autowired
    private MerchantService merchantService;
    @Autowired
    private TechnicianService technicianService;
    @Autowired
    private TicketRepository ticketRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private MerchantRepository merchantRepository;

    public Map<String, Object> getGlobalDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("total_comercios", merchantService.countMerchants());
        stats.put("comercios_activos", merchantRepository.countByStatus(MerchantStatus.ACTIVE));
        stats.put("comercios_pendientes", merchantService.countPendingMerchants());
        stats.put("total_tecnicos", technicianService.countTechnicians());
        stats.put("total_tickets", ticketRepository.count());
        stats.put("total_transacciones", transactionRepository.count());

        return stats;
    }
}