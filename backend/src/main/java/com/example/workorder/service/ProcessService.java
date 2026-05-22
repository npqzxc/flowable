package com.example.workorder.service;

import java.util.List;
import java.util.Map;

import com.example.workorder.dto.ProcessDeployRequest;

public interface ProcessService {

    Map<String, Object> deploy(String operator, ProcessDeployRequest request);

    List<Map<String, Object>> list();

    Map<String, Object> detail(String modelKey);
}
