package com.trl.ems.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.trl.ems.entity.Campaign;
import com.trl.ems.service.CampaignService;

@Controller
@RequestMapping("/campaigns")
public class CampaignUIController {

    @Autowired
    private CampaignService campaignService;

    @GetMapping
    public String listCampaigns(
            // 👇 value = "page" add pannunga
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Campaign> campaignPage = campaignService.getAllCampaigns(pageable);

        model.addAttribute("campaigns", campaignPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", campaignPage.getTotalPages());
        model.addAttribute("totalItems", campaignPage.getTotalElements());
        model.addAttribute("size", size);
        model.addAttribute("campaign", new Campaign());

        return "campaigns";
    }

    @PostMapping("/create")
    public String createCampaign(@ModelAttribute("campaign") Campaign campaign) {
        campaignService.createCampaign(campaign);
        return "redirect:/campaigns";
    }
}