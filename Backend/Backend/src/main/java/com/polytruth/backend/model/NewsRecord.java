package com.polytruth.backend.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "news_history")
public class NewsRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String content;

    private String language;
    private String label;
    private double confidence;
    private LocalDateTime checkedAt;

    // NEW FIELD: Stores who checked this news
    private String username;

    public NewsRecord() {}

    // Updated Constructor
    public NewsRecord(String content, String language, String label, double confidence, String username) {
        this.content = content;
        this.language = language;
        this.label = label;
        this.confidence = confidence;
        this.username = username;
        this.checkedAt = LocalDateTime.now();
    }

    // Getters
    public Long getId() { return id; }
    public String getContent() { return content; }
    public String getLanguage() { return language; }
    public String getLabel() { return label; }
    public double getConfidence() { return confidence; }
    public LocalDateTime getCheckedAt() { return checkedAt; }
    public String getUsername() { return username; }
}