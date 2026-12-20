package com.trl.ems.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EmailTestController {

    @Autowired
    private JavaMailSender mailSender;

    @GetMapping("/test-email")
    public String sendTestEmail(@RequestParam("to") String to) { 
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("skylordguy143@gmail.com"); // Unga Gmail address
            message.setTo(to);// Yaaruku anupanumo avanga email
            message.setSubject("Test Email from Spring Boot 🚀");
            message.setText("Congratulations! Unga Gmail SMTP setup perfect-a work aagudhu!");
            
            mailSender.send(message);
            return "✅ Email sent successfully to " + to;
        } catch (Exception e) {
            return "❌ Failed to send email. Error: " + e.getMessage();
        }
    }
}