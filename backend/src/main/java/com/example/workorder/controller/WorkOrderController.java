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
import com.example.workorder.dto.StartWorkOrderRequest;
import com.example.workorder.dto.TaskActionRequest;
import com.example.workorder.service.WorkOrderService;

@RestController
@RequestMapping("/api/workorders")
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    public WorkOrderController(WorkOrderService workOrderService) {
        this.workOrderService = workOrderService;
    }

    @PostMapping("/start")
    public ApiResponse<Map<String, Object>> start(
        @RequestHeader("X-User") String applicant,
        @Valid @RequestBody StartWorkOrderRequest request
    ) {
        return ApiResponse.ok("工单发起成功", workOrderService.startWorkOrder(applicant, request));
    }

    @GetMapping("/mine")
    public ApiResponse<List<Map<String, Object>>> mine(@RequestHeader("X-User") String username) {
        return ApiResponse.ok(workOrderService.myApplications(username));
    }

    @GetMapping("/todo")
    public ApiResponse<List<Map<String, Object>>> todo(@RequestHeader("X-User") String username) {
        return ApiResponse.ok(workOrderService.todoTasks(username));
    }

    @GetMapping("/done")
    public ApiResponse<List<Map<String, Object>>> done(@RequestHeader("X-User") String username) {
        return ApiResponse.ok(workOrderService.doneTasks(username));
    }

    @GetMapping("/cc")
    public ApiResponse<List<Map<String, Object>>> cc(@RequestHeader("X-User") String username) {
        return ApiResponse.ok(workOrderService.ccList(username));
    }

    @PostMapping("/tasks/{taskId}/approve")
    public ApiResponse<Map<String, Object>> approve(
        @RequestHeader("X-User") String username,
        @PathVariable String taskId,
        @Valid @RequestBody(required = false) TaskActionRequest request
    ) {
        return ApiResponse.ok("审批通过", workOrderService.approveTask(username, taskId, request));
    }

    @PostMapping("/tasks/{taskId}/reject")
    public ApiResponse<Map<String, Object>> reject(
        @RequestHeader("X-User") String username,
        @PathVariable String taskId,
        @Valid @RequestBody(required = false) TaskActionRequest request
    ) {
        return ApiResponse.ok("审批驳回", workOrderService.rejectTask(username, taskId, request));
    }

    @GetMapping("/{workOrderId}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long workOrderId) {
        return ApiResponse.ok(workOrderService.workOrderDetail(workOrderId));
    }
}
