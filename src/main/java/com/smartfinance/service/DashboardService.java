package com.smartfinance.service;

import com.smartfinance.dto.response.DashboardResponse;

public interface DashboardService {
    DashboardResponse getDashboardData(Long userId);
}
