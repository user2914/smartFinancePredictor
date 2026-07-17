package com.smartfinance.service;

import com.smartfinance.dto.response.PredictionResponse;

import java.util.List;

public interface PredictionService {
    PredictionResponse generatePrediction(Long userId, int targetMonth, int targetYear);
    List<PredictionResponse> getPredictionHistory(Long userId);
}
