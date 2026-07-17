package com.smartfinance.repository;

import com.smartfinance.entity.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PredictionRepository extends JpaRepository<Prediction, Long> {

    List<Prediction> findByUserIdOrderByTargetYearDescTargetMonthDesc(Long userId);

    Optional<Prediction> findByUserIdAndTargetMonthAndTargetYear(
            Long userId, int targetMonth, int targetYear);

    List<Prediction> findTop6ByUserIdOrderByTargetYearDescTargetMonthDesc(Long userId);
}
