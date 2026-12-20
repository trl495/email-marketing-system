package com.trl.ems.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.trl.ems.entity.EmailLog;

import java.util.List;

@Repository
public interface EmailLogRepository extends JpaRepository<EmailLog, Long> {

    // Find logs for a specific campaign
    List<EmailLog> findByCampaignId(Long campaignId);
 // Count total emails sent successfully
    long countByStatus(String status);
    // Analytics: Count how many emails were SENT for a campaign
    long countByCampaignIdAndStatus(Long campaignId, String status);
//    (Note: EmailLogRepository la countByCampaignIdAndStatus method dhaan namma Analytics Dashboard ku use aagum. Idhu Interview-la romba useful!) 
    // Analytics: Count how many emails FAILED
    long countByCampaignIdAndStatusAndStatus(Long campaignId, String status1, String status2); // Idhu complex, simple count use pannalam
}