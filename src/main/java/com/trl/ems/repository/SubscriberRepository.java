package com.trl.ems.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.trl.ems.entity.Subscriber;

import java.util.List;

@Repository
public interface SubscriberRepository extends JpaRepository<Subscriber, Long> {

    // Find all active subscribers (Email send panna idhu use aagum)
    List<Subscriber> findByIsActiveTrue();

    // Check if email already exists (Duplicate avoid panna)
    boolean existsByEmail(String email);
    
    // Find subscriber by email (Unsubscribe feature ku)
    Subscriber findByEmail(String email);
}