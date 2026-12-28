package com.polytruth.backend.model;

public class NewsRequest {
    private String content;
    private String language; // "en", "hi", "bn"

    public NewsRequest() {}

    public NewsRequest(String content, String language) {
        this.content = content;
        this.language = language;
    }

    // Getters and Setters
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }
}
