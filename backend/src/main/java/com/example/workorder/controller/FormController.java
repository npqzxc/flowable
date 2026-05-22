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
import com.example.workorder.dto.FormCreateRequest;
import com.example.workorder.dto.FormVersionCreateRequest;
import com.example.workorder.service.FormService;

@RestController
@RequestMapping("/api/forms")
public class FormController {

    private final FormService formService;

    public FormController(FormService formService) {
        this.formService = formService;
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> listForms() {
        return ApiResponse.ok(formService.listForms());
    }

    @GetMapping("/{formId}")
    public ApiResponse<Map<String, Object>> formDetail(@PathVariable Long formId) {
        return ApiResponse.ok(formService.getFormDetail(formId));
    }

    @GetMapping("/by-code/{formCode}/latest")
    public ApiResponse<Map<String, Object>> latestByCode(@PathVariable String formCode) {
        return ApiResponse.ok(formService.getLatestByCode(formCode));
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> createForm(
        @RequestHeader("X-User") String operator,
        @Valid @RequestBody FormCreateRequest request
    ) {
        return ApiResponse.ok("表单创建成功", formService.createForm(operator, request));
    }

    @PostMapping("/{formId}/versions")
    public ApiResponse<Map<String, Object>> addVersion(
        @RequestHeader("X-User") String operator,
        @PathVariable Long formId,
        @Valid @RequestBody FormVersionCreateRequest request
    ) {
        return ApiResponse.ok("表单新版本发布成功", formService.addFormVersion(operator, formId, request));
    }
}
