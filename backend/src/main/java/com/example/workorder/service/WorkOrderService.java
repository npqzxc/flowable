package com.example.workorder.service;

import java.util.List;
import java.util.Map;

import com.example.workorder.dto.StartWorkOrderRequest;
import com.example.workorder.dto.TaskActionRequest;

public interface WorkOrderService {

    Map<String, Object> startWorkOrder(String applicant, StartWorkOrderRequest request);

    List<Map<String, Object>> myApplications(String username);

    List<Map<String, Object>> todoTasks(String username);

    List<Map<String, Object>> doneTasks(String username);

    List<Map<String, Object>> ccList(String username);

    Map<String, Object> approveTask(String username, String taskId, TaskActionRequest request);

    Map<String, Object> rejectTask(String username, String taskId, TaskActionRequest request);

    Map<String, Object> workOrderDetail(Long workOrderId);
}
