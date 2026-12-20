package com.trl.ems.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "campaigns")
public class Campaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String subject;

    @Column(columnDefinition = "TEXT") // Long content store panna
    private String content;

    private String status = "DRAFT"; // DRAFT, SENDING, COMPLETED

    private LocalDateTime createdAt = LocalDateTime.now();
    
    private LocalDateTime scheduledAt;  // 👈 Email send aaganum date & time
    // Constructors
    public Campaign() {
    }

    public Campaign(String name, String subject, String content,LocalDateTime scheduledAt) {
        this.name = name;
        this.subject = subject;
        this.content = content;
        this.status = "SCHEDULED";
        this.scheduledAt = scheduledAt;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    // Getter & Setter add pannunga
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}