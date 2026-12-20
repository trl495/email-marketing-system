package com.trl.ems.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.trl.ems.entity.Campaign;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CampaignRepository extends JpaRepository<Campaign, Long> {

    // Find campaigns by status (e.g., DRAFT, SENDING, COMPLETED)
    List<Campaign> findByStatus(String status);
 // CampaignRepository.java la idha add pannunga

 // Scheduled time vantha campaigns-a kandupidikka
 List<Campaign> findByStatusAndScheduledAtBefore(String status, LocalDateTime time);
}