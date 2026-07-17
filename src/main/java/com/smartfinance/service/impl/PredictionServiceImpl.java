package com.smartfinance.service.impl;

import com.smartfinance.dto.response.PredictionResponse;
import com.smartfinance.entity.Prediction;
import com.smartfinance.entity.User;
import com.smartfinance.exception.ResourceNotFoundException;
import com.smartfinance.mapper.EntityMapper;
import com.smartfinance.repository.ExpenseRepository;
import com.smartfinance.repository.IncomeRepository;
import com.smartfinance.repository.PredictionRepository;
import com.smartfinance.repository.UserRepository;
import com.smartfinance.service.PredictionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PredictionServiceImpl implements PredictionService {

    private final PredictionRepository predictionRepository;
    private final ExpenseRepository expenseRepository;
    private final IncomeRepository incomeRepository;
    private final UserRepository userRepository;
    private final EntityMapper mapper;

    @Override
    @Transactional
    public PredictionResponse generatePrediction(Long userId, int targetMonth, int targetYear) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Get past 3 months of data to calculate Moving Average
        List<Object[]> last3MonthsExpenses = expenseRepository.findLastNMonthsTotals(userId, 3);
        
        BigDecimal predictedExpense = BigDecimal.ZERO;
        if (!last3MonthsExpenses.isEmpty()) {
            BigDecimal sum = BigDecimal.ZERO;
            for (Object[] row : last3MonthsExpenses) {
                sum = sum.add(new BigDecimal(row[2].toString()));
            }
            predictedExpense = sum.divide(new BigDecimal(last3MonthsExpenses.size()), 2, RoundingMode.HALF_UP);
        }

        // For income, let's just get the last month's income or average of last 3
        BigDecimal predictedIncome = BigDecimal.ZERO;
        List<Object[]> last3MonthsIncomes = incomeRepository.findMonthlyTotals(userId);
        if (!last3MonthsIncomes.isEmpty()) {
            // Reusing findMonthlyTotals, take last 3
            int startIdx = Math.max(0, last3MonthsIncomes.size() - 3);
            BigDecimal sum = BigDecimal.ZERO;
            int count = 0;
            for (int i = startIdx; i < last3MonthsIncomes.size(); i++) {
                sum = sum.add(new BigDecimal(last3MonthsIncomes.get(i)[2].toString()));
                count++;
            }
            predictedIncome = sum.divide(new BigDecimal(count), 2, RoundingMode.HALF_UP);
        }
        
        BigDecimal predictedSavings = predictedIncome.subtract(predictedExpense);
        
        // Confidence score logic (simplified)
        // If we have 3 months of data, confidence is higher (85%), else lower (50%)
        BigDecimal confidence = new BigDecimal(last3MonthsExpenses.size() == 3 ? "85.0" : "50.0");

        Optional<Prediction> existingOpt = predictionRepository.findByUserIdAndTargetMonthAndTargetYear(userId, targetMonth, targetYear);
        Prediction prediction;
        
        if (existingOpt.isPresent()) {
            prediction = existingOpt.get();
            prediction.setPredictedExpense(predictedExpense);
            prediction.setPredictedIncome(predictedIncome);
            prediction.setPredictedSavings(predictedSavings);
            prediction.setConfidenceScore(confidence);
            prediction.setAlgorithmUsed("3-Month Simple Moving Average (SMA)");
        } else {
            prediction = Prediction.builder()
                    .user(user)
                    .targetMonth(targetMonth)
                    .targetYear(targetYear)
                    .predictedExpense(predictedExpense)
                    .predictedIncome(predictedIncome)
                    .predictedSavings(predictedSavings)
                    .algorithmUsed("3-Month Simple Moving Average (SMA)")
                    .confidenceScore(confidence)
                    .build();
        }

        return mapper.toPredictionResponse(predictionRepository.save(prediction));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PredictionResponse> getPredictionHistory(Long userId) {
        return predictionRepository.findTop6ByUserIdOrderByTargetYearDescTargetMonthDesc(userId)
                .stream().map(mapper::toPredictionResponse).collect(Collectors.toList());
    }
}
