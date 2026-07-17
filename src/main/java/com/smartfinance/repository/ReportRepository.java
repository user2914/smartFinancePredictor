package com.smartfinance.repository;

import com.smartfinance.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {

    List<Report> findByUserIdOrderByGeneratedAtDesc(Long userId);

    List<Report> findByUserIdAndMonthAndYear(Long userId, int month, int year);
}
