package com.smartfinance.service;

import com.smartfinance.dto.request.LoginRequest;
import com.smartfinance.dto.request.RegisterRequest;
import com.smartfinance.dto.response.JwtResponse;

public interface AuthService {
    void registerUser(RegisterRequest request);
    JwtResponse authenticateUser(LoginRequest request);
}
