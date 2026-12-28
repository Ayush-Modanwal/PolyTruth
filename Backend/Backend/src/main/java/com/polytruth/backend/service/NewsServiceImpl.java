package com.polytruth.backend.service;

import com.polytruth.backend.model.NewsRecord;
import com.polytruth.backend.model.NewsRequest;
import com.polytruth.backend.model.PredictionResponse;
import com.polytruth.backend.repository.NewsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.List;

@Service
public class NewsServiceImpl implements NewsService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private NewsRepository newsRepository;

    // CONFIGURABLE URL
    // If running locally, it defaults to 127.0.0.1:5000
    // If running in Docker, we can override this environment variable to http://ml_service:5000
    @Value("${python.api.url:http://127.0.0.1:5000/predict}")
    private String pythonApiUrl;

    @Override
    public PredictionResponse verifyNews(NewsRequest request) {
        try {
            // Get the current logged-in username
            String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();

            // Prepare Request for Python
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<NewsRequest> entity = new HttpEntity<>(request, headers);

            // Call Python AI Model using the configurable URL
            PredictionResponse response = restTemplate.postForObject(
                    pythonApiUrl,
                    entity,
                    PredictionResponse.class
            );

            // Save result to Database
            if (response != null) {
                NewsRecord record = new NewsRecord(
                        request.getContent(),
                        request.getLanguage(),
                        response.getLabel(),
                        response.getConfidence(),
                        currentUsername
                );
                newsRepository.save(record);
            }

            return response;

        } catch (Exception e) {
            e.printStackTrace();
            return new PredictionResponse("Error", 0.0, "System Error: " + e.getMessage());
        }
    }

    @Override
    public List<NewsRecord> getHistory() {
        // Fetch only the history for the current user
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        return newsRepository.findAllByUsernameOrderByCheckedAtDesc(currentUsername);
    }
}