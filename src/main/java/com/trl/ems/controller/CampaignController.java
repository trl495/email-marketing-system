package com.trl.ems.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.trl.ems.entity.Campaign;
import com.trl.ems.service.CampaignService;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {

    @Autowired
    private CampaignService campaignService;

    // Create a new campaign
    @PostMapping
    public ResponseEntity<?> createCampaign(@RequestBody Campaign campaign) {
        // Service layer handles saving to DB and sending to RabbitMQ
        Campaign created = campaignService.createCampaign(campaign);
        return ResponseEntity.ok(created);
    }
    
    // Get all campaigns
    @GetMapping
    public ResponseEntity<?> getAllCampaigns() {
        return ResponseEntity.ok(campaignService.getAllCampaigns()); // Need to add this method in service
    }
}