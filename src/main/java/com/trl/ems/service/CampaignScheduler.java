package com.trl.ems.service;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.trl.ems.config.RabbitMQConfig;
import com.trl.ems.entity.Campaign;
import com.trl.ems.repository.CampaignRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CampaignScheduler {

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    // 👇 Every 60 seconds (1 minute) idhu run aagum
    @Scheduled(fixedRate = 60000)
    public void checkScheduledCampaigns() {
        LocalDateTime now = LocalDateTime.now();

        // SCHEDULED status la irukura campaigns, scheduledAt time passing aagiducha?
        List<Campaign> dueCampaigns = campaignRepository.findByStatusAndScheduledAtBefore("SCHEDULED", now);

        if (!dueCampaigns.isEmpty()) {
            System.out.println("⏰ Found " + dueCampaigns.size() + " campaigns to send!");
        }

        for (Campaign campaign : dueCampaigns) {
            System.out.println("🚀 Triggering scheduled campaign: " + campaign.getName() + " at " + now);

            // Status update to SENDING
            campaign.setStatus("SENDING");
            campaignRepository.save(campaign);

            // RabbitMQ-ku message anuppunga (EmailConsumer emails anuppum)
            rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.ROUTING_KEY,
                campaign.getId()
            );
        }
    }
}