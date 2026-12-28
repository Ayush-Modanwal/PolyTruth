package com.polytruth.backend.service;

import com.polytruth.backend.model.NewsRequest;
import com.polytruth.backend.model.PredictionResponse;
import com.polytruth.backend.model.NewsRecord;
import java.util.List;

public interface NewsService {
    PredictionResponse verifyNews(NewsRequest request);
    List<NewsRecord> getHistory();
}