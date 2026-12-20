package com.trl.ems.consumer;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.trl.ems.config.RabbitMQConfig;
import com.trl.ems.entity.Campaign;
import com.trl.ems.entity.EmailLog;
import com.trl.ems.entity.Subscriber;
import com.trl.ems.repository.CampaignRepository;
import com.trl.ems.repository.EmailLogRepository;
import com.trl.ems.repository.SubscriberRepository;
import com.trl.ems.service.EmailService;
import java.util.List;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EmailConsumer {

    @Autowired
    private EmailService emailService;

    @Autowired
    private SubscriberRepository subscriberRepository;

    @Autowired
    private CampaignRepository campaignRepository;

    // 👇 Idhu dhaan mukkiyam! Class-kulla top-la add pannanum
    @Autowired
    private EmailLogRepository emailLogRepository; 

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void listen(Long campaignId) {
        System.out.println("🚀 Starting email process for Campaign ID: " + campaignId);

        Campaign campaign = campaignRepository.findById(campaignId).orElse(null);
        if (campaign == null) return;

        campaign.setStatus("SENDING");
        campaignRepository.save(campaign);

        List<Subscriber> subscribers = subscriberRepository.findByIsActiveTrue();

        for (Subscriber subscriber : subscribers) {
            boolean success = true;
            try {
                emailService.sendEmail(
                    subscriber.getEmail(),
                    campaign.getSubject(),
                    campaign.getContent()
                );
            } catch (Exception e) {
                success = false;
                System.out.println("❌ Failed to send to " + subscriber.getEmail());
            }

            // Save Log (Error varudhu na, EmailLog import aagala nu check pannunga)
            EmailLog log = new EmailLog();
            log.setCampaignId(campaignId);
            log.setSubscriberId(subscriber.getId());
            log.setStatus(success ? "SENT" : "FAILED");
            emailLogRepository.save(log);
            
            // Small delay
            try { Thread.sleep(1000); } catch (InterruptedException e) { e.printStackTrace(); }
        }

        campaign.setStatus("COMPLETED");
        campaignRepository.save(campaign);
        
        System.out.println("✅ Email process completed for Campaign ID: " + campaignId);
    }
}