package com.smartfinance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Smart Finance Predictor — Application Entry Point
 *
 * <p>AI-powered Personal Finance Management System that helps users track income,
 * expenses, budgets, and savings while predicting future financial trends using
 * Moving Average and Linear Regression algorithms.
 *
 * <p>Tech Stack:
 * <ul>
 *   <li>Backend  : Java 21 · Spring Boot 3 · Spring MVC · Spring Security · JWT</li>
 *   <li>ORM      : Spring Data JPA (Hibernate)</li>
 *   <li>Database : MySQL 8</li>
 *   <li>Frontend : HTML5 · Bootstrap 5 · Chart.js · Font Awesome</li>
 * </ul>
 *
 * <p>API Base URL : http://localhost:8080/api
 * <p>Swagger UI   : http://localhost:8080/swagger-ui.html
 *
 * @author  SmartFinance Dev Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableScheduling       // enables @Scheduled tasks (e.g. monthly notification reminders)
@EnableConfigurationProperties
public class SmartFinancePredictorApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartFinancePredictorApplication.class, args);

        System.out.println("""
                ╔══════════════════════════════════════════════════════════╗
                ║           SMART FINANCE PREDICTOR — STARTED             ║
                ╠══════════════════════════════════════════════════════════╣
                ║  REST API   : http://localhost:8080/api                  ║
                ║  Swagger UI : http://localhost:8080/swagger-ui.html      ║
                ║  Dashboard  : http://localhost:8080/dashboard.html       ║
                ╚══════════════════════════════════════════════════════════╝
                """);
    }
}
