package com.example.workorder.service;

import com.example.workorder.dto.LoginRequest;
import com.example.workorder.dto.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}
