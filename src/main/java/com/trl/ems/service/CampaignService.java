package com.trl.ems.service;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.trl.ems.config.RabbitMQConfig;
import com.trl.ems.entity.Campaign;
import com.trl.ems.repository.CampaignRepository;

@Service
public class CampaignService {

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

//    public Campaign createCampaign(Campaign campaign) {
//    	 // Scheduled time future la irundha
//    	 if (campaign.getScheduledAt() == null && !campaign.getScheduledAt().isAfter(LocalDateTime.now())) {
//    		 campaign.setStatus("SENDING");
//    	        campaign.setScheduledAt(LocalDateTime.now()); // Set current time
//        } else {
//           
//        	 campaign.setStatus("SCHEDULED");
//        }
//        
//        // 1. Save Campaign to DB
//        Campaign savedCampaign = campaignRepository.save(campaign);
//
//        // Immediate send na, direct-a RabbitMQ-ku anuppunga
//        if ("SENDING".equals(savedCampaign.getStatus())) {
//            rabbitTemplate.convertAndSend(
//                RabbitMQConfig.EXCHANGE,
//                RabbitMQConfig.ROUTING_KEY,
//                savedCampaign.getId()
//            );
//        }
//        return savedCampaign;
//    }
    public Campaign createCampaign(Campaign campaign) {
        // 🔒 NULL-SAFE CHECK - scheduledAt null na immediate send
        if (campaign.getScheduledAt() == null || !campaign.getScheduledAt().isAfter(LocalDateTime.now())) {
            campaign.setScheduledAt(LocalDateTime.now());
            campaign.setStatus("SENDING");
        } else {
            campaign.setStatus("SCHEDULED");
        }

        Campaign savedCampaign = campaignRepository.save(campaign);

        // Immediate send na mattum RabbitMQ-ku anuppunga
        if ("SENDING".equals(savedCampaign.getStatus())) {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE,
                    RabbitMQConfig.ROUTING_KEY,
                    savedCampaign.getId()
            );
        }

        return savedCampaign;
    }
   
    public List<Campaign> getAllCampaigns() {
        return campaignRepository.findAll();
    }
    
 // 👇 Pudhu method add pannunga
    public Page<Campaign> getAllCampaigns(Pageable pageable) {
        return campaignRepository.findAll(pageable);
    }
    
    public void updateCampaignStatus(Long campaignId, String status) {
        Campaign campaign = campaignRepository.findById(campaignId).orElse(null);
        if (campaign != null) {
            campaign.setStatus(status);
            campaignRepository.save(campaign);
        }
    }
}