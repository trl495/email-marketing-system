package com.trl.ems.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.trl.ems.service.AnalyticsService;

@Controller
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping("/analytics")
    public String dashboard(Model model) {
        model.addAttribute("totalSent", analyticsService.getTotalSent());
        model.addAttribute("totalFailed", analyticsService.getTotalFailed());
        model.addAttribute("totalLogs", analyticsService.getTotalLogs());
        return "analytics";
    }
    // 👇 HTMX endpoint - Just the cards HTML return pannum
    @GetMapping("/analytics/stats")
    public String stats(Model model) {
        model.addAttribute("totalSent", analyticsService.getTotalSent());
        model.addAttribute("totalFailed", analyticsService.getTotalFailed());
        model.addAttribute("totalLogs", analyticsService.getTotalLogs());
        return "analytics :: .cards"; // Only return the cards section
    }
}