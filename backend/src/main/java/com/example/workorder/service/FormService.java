package com.example.workorder.service;

import java.util.List;
import java.util.Map;

import com.example.workorder.dto.FormCreateRequest;
import com.example.workorder.dto.FormVersionCreateRequest;

public interface FormService {

    Map<String, Object> createForm(String operator, FormCreateRequest request);

    Map<String, Object> addFormVersion(String operator, Long formId, FormVersionCreateRequest request);

    List<Map<String, Object>> listForms();

    Map<String, Object> getFormDetail(Long formId);

    Map<String, Object> getLatestByCode(String formCode);
}
