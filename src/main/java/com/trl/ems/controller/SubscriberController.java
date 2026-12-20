package com.trl.ems.controller;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.trl.ems.entity.Subscriber;
import com.trl.ems.repository.SubscriberRepository;

@RestController
@RequestMapping("/api/subscribers")
public class SubscriberController {

    @Autowired
    private SubscriberRepository subscriberRepository;

    // Add a new subscriber
    @PostMapping
    public ResponseEntity<?> addSubscriber(@RequestBody Subscriber subscriber) {
        // Check if email already exists
        if (subscriberRepository.existsByEmail(subscriber.getEmail())) {
            return ResponseEntity.badRequest().body("Email already exists!");
        }
        
        Subscriber saved = subscriberRepository.save(subscriber);
        return ResponseEntity.ok(saved);
    }
    
    // Get all subscribers
    @GetMapping
    public ResponseEntity<?> getAllSubscribers() {
        return ResponseEntity.ok(subscriberRepository.findAll());
    }
}