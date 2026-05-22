package com.example.workorder.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.workorder.dto.ApiResponse;
import com.example.workorder.entity.AppUser;
import com.example.workorder.repository.AppUserRepository;
import com.example.workorder.service.UserContextService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final AppUserRepository appUserRepository;
    private final UserContextService userContextService;

    public UserController(AppUserRepository appUserRepository, UserContextService userContextService) {
        this.appUserRepository = appUserRepository;
        this.userContextService = userContextService;
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> listUsers(@RequestHeader("X-User") String username) {
        userContextService.requireUser(username);
        List<Map<String, Object>> users = appUserRepository.findAll().stream()
            .filter(AppUser::getEnabled)
            .map(user -> {
                Map<String, Object> item = new HashMap<String, Object>();
                item.put("username", user.getUsername());
                item.put("displayName", user.getDisplayName());
                item.put("roleCode", user.getRoleCode());
                return item;
            })
            .collect(Collectors.toList());
        return ApiResponse.ok(users);
    }
}
