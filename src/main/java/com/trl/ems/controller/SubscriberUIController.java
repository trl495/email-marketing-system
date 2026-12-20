package com.trl.ems.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.trl.ems.entity.Subscriber;
import com.trl.ems.repository.SubscriberRepository;

@Controller
@RequestMapping("/subscribers")
public class SubscriberUIController {

    @Autowired
    private SubscriberRepository subscriberRepository;

    @GetMapping
    public String listSubscribers(
            // 👇 value = "page" add pannunga
            @RequestParam(value = "page", defaultValue = "0") int page,  
            @RequestParam(value = "size", defaultValue = "10") int size, 
            Model model) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Subscriber> subscriberPage = subscriberRepository.findAll(pageable);

        model.addAttribute("subscribers", subscriberPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", subscriberPage.getTotalPages());
        model.addAttribute("totalItems", subscriberPage.getTotalElements());
        model.addAttribute("size", size);
        model.addAttribute("subscriber", new Subscriber());

        return "subscribers";
    }

 // 👇 FIXED: Duplicate check add pannitom
    @PostMapping("/add")
    public String addSubscriber(@ModelAttribute("subscriber") Subscriber subscriber,
                                RedirectAttributes redirectAttributes) {
        
        // 🔒 Duplicate email check
        if (subscriberRepository.existsByEmail(subscriber.getEmail())) {
            redirectAttributes.addFlashAttribute("error", "❌ Email already exists!");
            return "redirect:/subscribers";
        }

        subscriberRepository.save(subscriber);
        redirectAttributes.addFlashAttribute("success", "✅ Subscriber added successfully!");
        return "redirect:/subscribers";
    }
}