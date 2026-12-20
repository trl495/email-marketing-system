package com.trl.ems.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.trl.ems.repository.EmailLogRepository;

@Service
public class AnalyticsService {

    @Autowired
    private EmailLogRepository emailLogRepository;

    public long getTotalSent() {
        return emailLogRepository.countByStatus("SENT");
    }

    public long getTotalFailed() {
        return emailLogRepository.countByStatus("FAILED");
    }
    
    public long getTotalLogs() {
        return emailLogRepository.count();
    }
}