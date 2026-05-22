package com.example.workorder.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.flowable.variable.api.history.HistoricVariableInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.workorder.dto.StartWorkOrderRequest;
import com.example.workorder.dto.TaskActionRequest;
import com.example.workorder.entity.AppUser;
import com.example.workorder.entity.ApprovalRecord;
import com.example.workorder.entity.CarbonCopyRecord;
import com.example.workorder.entity.DynamicForm;
import com.example.workorder.entity.DynamicFormVersion;
import com.example.workorder.entity.ProcessModel;
import com.example.workorder.entity.WorkOrder;
import com.example.workorder.enums.ApprovalAction;
import com.example.workorder.enums.WorkOrderStatus;
import com.example.workorder.exception.BusinessException;
import com.example.workorder.exception.UnauthorizedException;
import com.example.workorder.repository.AppUserRepository;
import com.example.workorder.repository.ApprovalRecordRepository;
import com.example.workorder.repository.CarbonCopyRecordRepository;
import com.example.workorder.repository.DynamicFormRepository;
import com.example.workorder.repository.DynamicFormVersionRepository;
import com.example.workorder.repository.ProcessModelRepository;
import com.example.workorder.repository.WorkOrderRepository;
import com.example.workorder.service.UserContextService;
import com.example.workorder.service.WorkOrderService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class WorkOrderServiceImpl implements WorkOrderService {

    private static final Logger log = LoggerFactory.getLogger(WorkOrderServiceImpl.class);

    private final ProcessModelRepository processModelRepository;
    private final DynamicFormRepository dynamicFormRepository;
    private final DynamicFormVersionRepository dynamicFormVersionRepository;
    private final WorkOrderRepository workOrderRepository;
    private final ApprovalRecordRepository approvalRecordRepository;
    private final CarbonCopyRecordRepository carbonCopyRecordRepository;
    private final AppUserRepository appUserRepository;
    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final HistoryService historyService;
    private final ObjectMapper objectMapper;
    private final UserContextService userContextService;

    public WorkOrderServiceImpl(
        ProcessModelRepository processModelRepository,
        DynamicFormRepository dynamicFormRepository,
        DynamicFormVersionRepository dynamicFormVersionRepository,
        WorkOrderRepository workOrderRepository,
        ApprovalRecordRepository approvalRecordRepository,
        CarbonCopyRecordRepository carbonCopyRecordRepository,
        AppUserRepository appUserRepository,
        RuntimeService runtimeService,
        TaskService taskService,
        HistoryService historyService,
        ObjectMapper objectMapper,
        UserContextService userContextService
    ) {
        this.processModelRepository = processModelRepository;
        this.dynamicFormRepository = dynamicFormRepository;
        this.dynamicFormVersionRepository = dynamicFormVersionRepository;
        this.workOrderRepository = workOrderRepository;
        this.approvalRecordRepository = approvalRecordRepository;
        this.carbonCopyRecordRepository = carbonCopyRecordRepository;
        this.appUserRepository = appUserRepository;
        this.runtimeService = runtimeService;
        this.taskService = taskService;
        this.historyService = historyService;
        this.objectMapper = objectMapper;
        this.userContextService = userContextService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> startWorkOrder(String applicant, StartWorkOrderRequest request) {
        AppUser loginUser = userContextService.requireUser(applicant);
        ProcessModel processModel = processModelRepository.findByModelKey(request.getProcessModelKey())
            .orElseThrow(() -> new BusinessException("流程不存在"));
        DynamicForm form = dynamicFormRepository.findByFormCode(processModel.getFormCode())
            .orElseThrow(() -> new BusinessException("流程绑定的表单不存在"));
        DynamicFormVersion formVersion = dynamicFormVersionRepository.findFirstByFormOrderByVersionNoDesc(form)
            .orElseThrow(() -> new BusinessException("表单版本不存在"));

        String formDataJson = toJson(request.getFormData());

        WorkOrder workOrder = new WorkOrder();
        workOrder.setTitle(request.getTitle());
        workOrder.setApplicantUsername(loginUser.getUsername());
        workOrder.setProcessModelKey(processModel.getModelKey());
        workOrder.setProcessDefinitionId(processModel.getProcessDefinitionId());
        workOrder.setFormVersionId(formVersion.getId());
        workOrder.setFormDataJson(formDataJson);
        workOrder.setStatus(WorkOrderStatus.DRAFT);
        WorkOrder persisted = workOrderRepository.save(workOrder);

        Map<String, Object> variables = new HashMap<String, Object>();
        variables.put("applicant", loginUser.getUsername());
        variables.put("workOrderId", persisted.getId());
        variables.put("formDataJson", formDataJson);
        variables.put("approved", true);
        variables.put("rejected", false);

        ProcessInstance processInstance = runtimeService.startProcessInstanceById(
            processModel.getProcessDefinitionId(),
            persisted.getId().toString(),
            variables
        );

        persisted.setProcessInstanceId(processInstance.getId());
        persisted.setStatus(WorkOrderStatus.RUNNING);
        updateCurrentTaskInfo(persisted);
        WorkOrder saved = workOrderRepository.save(persisted);

        ApprovalRecord submitRecord = new ApprovalRecord();
        submitRecord.setWorkOrderId(saved.getId());
        submitRecord.setTaskId("START");
        submitRecord.setTaskName("发起工单");
        submitRecord.setApproverUsername(loginUser.getUsername());
        submitRecord.setAction(ApprovalAction.SUBMIT);
        submitRecord.setCommentText("提交工单");
        approvalRecordRepository.save(submitRecord);

        if (request.getCcUsers() != null && !request.getCcUsers().isEmpty()) {
            for (String ccUser : request.getCcUsers()) {
                if (StringUtils.isBlank(ccUser) || ccUser.equals(loginUser.getUsername())) {
                    continue;
                }
                if (appUserRepository.existsByUsername(ccUser)) {
                    CarbonCopyRecord ccRecord = new CarbonCopyRecord();
                    ccRecord.setWorkOrderId(saved.getId());
                    ccRecord.setUsername(ccUser);
                    ccRecord.setReadFlag(false);
                    carbonCopyRecordRepository.save(ccRecord);
                }
            }
        }

        log.info("工单发起成功, workOrderId={}, processInstanceId={}, applicant={}", saved.getId(), processInstance.getId(), applicant);
        return toWorkOrderSummary(saved);
    }

    @Override
    public List<Map<String, Object>> myApplications(String username) {
        userContextService.requireUser(username);
        List<WorkOrder> items = workOrderRepository.findByApplicantUsernameOrderByCreatedAtDesc(username);
        return items.stream().map(this::refreshAndSummary).collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> todoTasks(String username) {
        userContextService.requireUser(username);
        List<Task> tasks = taskService.createTaskQuery()
            .taskAssignee(username)
            .orderByTaskCreateTime()
            .desc()
            .list();

        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (Task task : tasks) {
            Optional<WorkOrder> optionalWorkOrder = workOrderRepository.findByProcessInstanceId(task.getProcessInstanceId());
            if (!optionalWorkOrder.isPresent()) {
                continue;
            }
            WorkOrder workOrder = refreshStatus(optionalWorkOrder.get());
            Map<String, Object> item = toWorkOrderSummary(workOrder);
            item.put("taskId", task.getId());
            item.put("taskName", task.getName());
            item.put("taskCreateTime", task.getCreateTime());
            result.add(item);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> doneTasks(String username) {
        userContextService.requireUser(username);
        List<HistoricTaskInstance> tasks = historyService.createHistoricTaskInstanceQuery()
            .taskAssignee(username)
            .finished()
            .orderByHistoricTaskInstanceEndTime()
            .desc()
            .list();

        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (HistoricTaskInstance task : tasks) {
            Optional<WorkOrder> optionalWorkOrder = workOrderRepository.findByProcessInstanceId(task.getProcessInstanceId());
            if (!optionalWorkOrder.isPresent()) {
                continue;
            }
            WorkOrder workOrder = refreshStatus(optionalWorkOrder.get());
            Map<String, Object> item = toWorkOrderSummary(workOrder);
            item.put("taskId", task.getId());
            item.put("taskName", task.getName());
            item.put("taskEndTime", task.getEndTime());
            result.add(item);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> ccList(String username) {
        userContextService.requireUser(username);
        List<CarbonCopyRecord> ccRecords = carbonCopyRecordRepository.findByUsernameOrderByCreatedAtDesc(username);

        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (CarbonCopyRecord cc : ccRecords) {
            Optional<WorkOrder> optional = workOrderRepository.findById(cc.getWorkOrderId());
            if (!optional.isPresent()) {
                continue;
            }
            WorkOrder workOrder = refreshStatus(optional.get());
            Map<String, Object> item = toWorkOrderSummary(workOrder);
            item.put("ccRead", cc.getReadFlag());
            item.put("ccCreatedAt", cc.getCreatedAt());
            result.add(item);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> approveTask(String username, String taskId, TaskActionRequest request) {
        userContextService.requireUser(username);
        return completeTask(username, taskId, request, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> rejectTask(String username, String taskId, TaskActionRequest request) {
        userContextService.requireUser(username);
        return completeTask(username, taskId, request, false);
    }

    @Override
    public Map<String, Object> workOrderDetail(Long workOrderId) {
        WorkOrder workOrder = workOrderRepository.findById(workOrderId)
            .orElseThrow(() -> new BusinessException("工单不存在"));

        WorkOrder latest = refreshStatus(workOrder);

        Map<String, Object> detail = new HashMap<String, Object>(toWorkOrderSummary(latest));
        detail.put("formData", toMap(latest.getFormDataJson()));
        detail.put("formDataJson", latest.getFormDataJson());

        List<ApprovalRecord> records = approvalRecordRepository.findByWorkOrderIdOrderByCreatedAtAsc(workOrderId);
        List<Map<String, Object>> recordItems = new ArrayList<Map<String, Object>>();
        for (ApprovalRecord record : records) {
            Map<String, Object> item = new HashMap<String, Object>();
            item.put("id", record.getId());
            item.put("taskId", record.getTaskId());
            item.put("taskName", record.getTaskName());
            item.put("approverUsername", record.getApproverUsername());
            item.put("action", record.getAction());
            item.put("commentText", record.getCommentText());
            item.put("createdAt", record.getCreatedAt());
            recordItems.add(item);
        }
        detail.put("approvalRecords", recordItems);

        List<CarbonCopyRecord> ccRecords = carbonCopyRecordRepository.findByWorkOrderId(workOrderId);
        List<Map<String, Object>> ccUsers = new ArrayList<Map<String, Object>>();
        for (CarbonCopyRecord cc : ccRecords) {
            Map<String, Object> item = new HashMap<String, Object>();
            item.put("username", cc.getUsername());
            item.put("readFlag", cc.getReadFlag());
            ccUsers.add(item);
        }
        detail.put("ccUsers", ccUsers);
        return detail;
    }

    private Map<String, Object> completeTask(String username, String taskId, TaskActionRequest request, boolean approved) {
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        if (task == null) {
            throw new BusinessException("待办任务不存在");
        }
        if (!username.equals(task.getAssignee())) {
            throw new UnauthorizedException("当前任务不属于该审批人");
        }

        WorkOrder workOrder = workOrderRepository.findByProcessInstanceId(task.getProcessInstanceId())
            .orElseThrow(() -> new BusinessException("任务关联工单不存在"));

        Map<String, Object> variables = new HashMap<String, Object>();
        variables.put("approved", approved);
        variables.put("rejected", !approved);
        taskService.complete(taskId, variables);

        ApprovalRecord record = new ApprovalRecord();
        record.setWorkOrderId(workOrder.getId());
        record.setTaskId(taskId);
        record.setTaskName(task.getName());
        record.setApproverUsername(username);
        record.setAction(approved ? ApprovalAction.APPROVE : ApprovalAction.REJECT);
        record.setCommentText(request == null ? null : request.getCommentText());
        approvalRecordRepository.save(record);

        WorkOrder latest = refreshStatus(workOrder);
        log.info("工单审批完成, workOrderId={}, taskId={}, approved={}, operator={}", workOrder.getId(), taskId, approved, username);
        return toWorkOrderSummary(latest);
    }

    private Map<String, Object> refreshAndSummary(WorkOrder workOrder) {
        WorkOrder refreshed = refreshStatus(workOrder);
        return toWorkOrderSummary(refreshed);
    }

    private WorkOrder refreshStatus(WorkOrder workOrder) {
        if (StringUtils.isBlank(workOrder.getProcessInstanceId())) {
            return workOrder;
        }

        ProcessInstance runtimeInstance = runtimeService.createProcessInstanceQuery()
            .processInstanceId(workOrder.getProcessInstanceId())
            .singleResult();

        if (runtimeInstance != null) {
            workOrder.setStatus(WorkOrderStatus.RUNNING);
            updateCurrentTaskInfo(workOrder);
            return workOrderRepository.save(workOrder);
        }

        HistoricVariableInstance rejectedVar = historyService.createHistoricVariableInstanceQuery()
            .processInstanceId(workOrder.getProcessInstanceId())
            .variableName("rejected")
            .singleResult();

        boolean rejected = rejectedVar != null && Boolean.TRUE.equals(rejectedVar.getValue());
        workOrder.setStatus(rejected ? WorkOrderStatus.REJECTED : WorkOrderStatus.APPROVED);
        workOrder.setCurrentTaskId(null);
        workOrder.setCurrentTaskName(null);
        return workOrderRepository.save(workOrder);
    }

    private void updateCurrentTaskInfo(WorkOrder workOrder) {
        Task currentTask = taskService.createTaskQuery()
            .processInstanceId(workOrder.getProcessInstanceId())
            .singleResult();
        if (currentTask == null) {
            workOrder.setCurrentTaskId(null);
            workOrder.setCurrentTaskName(null);
            return;
        }
        workOrder.setCurrentTaskId(currentTask.getId());
        workOrder.setCurrentTaskName(currentTask.getName());
    }

    private Map<String, Object> toWorkOrderSummary(WorkOrder workOrder) {
        Map<String, Object> item = new HashMap<String, Object>();
        item.put("id", workOrder.getId());
        item.put("title", workOrder.getTitle());
        item.put("applicantUsername", workOrder.getApplicantUsername());
        item.put("processModelKey", workOrder.getProcessModelKey());
        item.put("processDefinitionId", workOrder.getProcessDefinitionId());
        item.put("processInstanceId", workOrder.getProcessInstanceId());
        item.put("formVersionId", workOrder.getFormVersionId());
        item.put("status", workOrder.getStatus());
        item.put("currentTaskId", workOrder.getCurrentTaskId());
        item.put("currentTaskName", workOrder.getCurrentTaskName());
        item.put("createdAt", workOrder.getCreatedAt());
        item.put("updatedAt", workOrder.getUpdatedAt());
        return item;
    }

    private String toJson(Map<String, Object> data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (Exception ex) {
            throw new BusinessException("表单数据序列化失败");
        }
    }

    private Map<String, Object> toMap(String json) {
        if (StringUtils.isBlank(json)) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {
            });
        } catch (Exception ex) {
            log.warn("解析表单数据失败, json={}", json, ex);
            return Collections.emptyMap();
        }
    }
}
