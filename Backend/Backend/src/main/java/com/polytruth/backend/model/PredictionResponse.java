package com.polytruth.backend.model;

public class PredictionResponse {
    private String label;      // "Fake" or "Real"
    private double confidence; // e.g., 95.5
    private String message;    // Any extra info

    public PredictionResponse(String label, double confidence, String message) {
        this.label = label;
        this.confidence = confidence;
        this.message = message;
    }

    // Getters and Setters
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}