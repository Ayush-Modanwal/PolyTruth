package com.polytruth.backend.controller;

import com.polytruth.backend.model.NewsRequest;
import com.polytruth.backend.model.PredictionResponse;
import com.polytruth.backend.model.NewsRecord;
import com.polytruth.backend.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/news")
@CrossOrigin(origins = "*") // Allows the frontend (HTML file) to communicate with this backend
public class NewsController {

    @Autowired
    private NewsService newsService;

    // Endpoint to verify news (Connects to Python via Service)
    @PostMapping("/verify")
    public ResponseEntity<PredictionResponse> verifyNews(@RequestBody NewsRequest request) {
        PredictionResponse result = newsService.verifyNews(request);
        return ResponseEntity.ok(result);
    }

    // New Endpoint to get history from the Database
    @GetMapping("/history")
    public ResponseEntity<List<NewsRecord>> getHistory() {
        List<NewsRecord> history = newsService.getHistory();
        return ResponseEntity.ok(history);
    }
}