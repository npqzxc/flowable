package com.example.workorder.service.impl;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;

import org.springframework.stereotype.Service;

import com.example.workorder.dto.LoginRequest;
import com.example.workorder.dto.LoginResponse;
import com.example.workorder.entity.AppUser;
import com.example.workorder.exception.BusinessException;
import com.example.workorder.repository.AppUserRepository;
import com.example.workorder.service.AuthService;

@Service
public class AuthServiceImpl implements AuthService {

    private final AppUserRepository appUserRepository;

    public AuthServiceImpl(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        AppUser user = appUserRepository.findByUsernameAndEnabledTrue(request.getUsername())
            .orElseThrow(() -> new BusinessException("用户名或密码错误"));
        if (!user.getPassword().equals(request.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        LoginResponse response = new LoginResponse();
        String tokenRaw = user.getUsername() + ":" + LocalDateTime.now();
        response.setToken(Base64.getEncoder().encodeToString(tokenRaw.getBytes(StandardCharsets.UTF_8)));
        response.setUsername(user.getUsername());
        response.setDisplayName(user.getDisplayName());
        response.setRoleCode(user.getRoleCode());
        return response;
    }
}
