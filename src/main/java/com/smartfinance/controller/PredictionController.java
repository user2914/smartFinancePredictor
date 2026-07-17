package com.smartfinance.controller;

import com.smartfinance.dto.response.PredictionResponse;
import com.smartfinance.security.UserDetailsImpl;
import com.smartfinance.service.PredictionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prediction")
@RequiredArgsConstructor
public class PredictionController {

    private final PredictionService predictionService;

    @PostMapping("/generate")
    public ResponseEntity<PredictionResponse> generatePrediction(
            @RequestParam int targetMonth,
            @RequestParam int targetYear,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(predictionService.generatePrediction(userDetails.getId(), targetMonth, targetYear));
    }

    @GetMapping("/history")
    public ResponseEntity<List<PredictionResponse>> getPredictionHistory(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(predictionService.getPredictionHistory(userDetails.getId()));
    }
}
