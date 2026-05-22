package com.example.workorder.controller;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.workorder.dto.ApiResponse;
import com.example.workorder.dto.ProcessDeployRequest;
import com.example.workorder.service.ProcessService;

@RestController
@RequestMapping("/api/processes")
public class ProcessController {

    private final ProcessService processService;

    public ProcessController(ProcessService processService) {
        this.processService = processService;
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list() {
        return ApiResponse.ok(processService.list());
    }

    @GetMapping("/{modelKey}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable String modelKey) {
        return ApiResponse.ok(processService.detail(modelKey));
    }

    @PostMapping("/deploy")
    public ApiResponse<Map<String, Object>> deploy(
        @RequestHeader("X-User") String operator,
        @Valid @RequestBody ProcessDeployRequest request
    ) {
        return ApiResponse.ok("流程部署成功", processService.deploy(operator, request));
    }
}
