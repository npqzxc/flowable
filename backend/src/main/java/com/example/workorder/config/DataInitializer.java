package com.example.workorder.config;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.ProcessDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.workorder.dto.StartWorkOrderRequest;
import com.example.workorder.entity.AppUser;
import com.example.workorder.entity.DynamicForm;
import com.example.workorder.entity.DynamicFormVersion;
import com.example.workorder.entity.ProcessModel;
import com.example.workorder.repository.AppUserRepository;
import com.example.workorder.repository.DynamicFormRepository;
import com.example.workorder.repository.DynamicFormVersionRepository;
import com.example.workorder.repository.ProcessModelRepository;
import com.example.workorder.repository.WorkOrderRepository;
import com.example.workorder.service.WorkOrderService;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final AppUserRepository appUserRepository;
    private final DynamicFormRepository dynamicFormRepository;
    private final DynamicFormVersionRepository dynamicFormVersionRepository;
    private final ProcessModelRepository processModelRepository;
    private final WorkOrderRepository workOrderRepository;
    private final RepositoryService repositoryService;
    private final WorkOrderService workOrderService;

    public DataInitializer(
        AppUserRepository appUserRepository,
        DynamicFormRepository dynamicFormRepository,
        DynamicFormVersionRepository dynamicFormVersionRepository,
        ProcessModelRepository processModelRepository,
        WorkOrderRepository workOrderRepository,
        RepositoryService repositoryService,
        WorkOrderService workOrderService
    ) {
        this.appUserRepository = appUserRepository;
        this.dynamicFormRepository = dynamicFormRepository;
        this.dynamicFormVersionRepository = dynamicFormVersionRepository;
        this.processModelRepository = processModelRepository;
        this.workOrderRepository = workOrderRepository;
        this.repositoryService = repositoryService;
        this.workOrderService = workOrderService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(String... args) {
        seedUsers();
        seedFormAndProcess();
        seedSampleWorkOrder();
    }

    private void seedUsers() {
        if (appUserRepository.count() > 0) {
            return;
        }
        appUserRepository.save(buildUser("admin", "123456", "系统管理员", "ADMIN"));
        appUserRepository.save(buildUser("requester", "123456", "发起人", "USER"));
        appUserRepository.save(buildUser("reviewer1", "123456", "一级审批人", "REVIEWER"));
        appUserRepository.save(buildUser("reviewer2", "123456", "二级审批人", "REVIEWER"));
        appUserRepository.save(buildUser("observer", "123456", "抄送用户", "USER"));
        log.info("初始化用户完成");
    }

    private AppUser buildUser(String username, String password, String displayName, String roleCode) {
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPassword(password);
        user.setDisplayName(displayName);
        user.setRoleCode(roleCode);
        user.setEnabled(true);
        return user;
    }

    private void seedFormAndProcess() {
        DynamicForm form = dynamicFormRepository.findByFormCode("LEAVE_FORM").orElse(null);
        if (form == null) {
            form = new DynamicForm();
            form.setFormCode("LEAVE_FORM");
            form.setFormName("请假申请表");
            form.setDescription("用于演示工单发起与审批流程");
            form.setLatestVersion(1);
            form = dynamicFormRepository.save(form);

            DynamicFormVersion version = new DynamicFormVersion();
            version.setForm(form);
            version.setVersionNo(1);
            version.setPublished(true);
            version.setSchemaJson("[{\"id\":\"reason\",\"label\":\"请假原因\",\"type\":\"textarea\",\"required\":true},{\"id\":\"days\",\"label\":\"请假天数\",\"type\":\"number\",\"required\":true},{\"id\":\"startDate\",\"label\":\"开始日期\",\"type\":\"date\",\"required\":true}]");
            dynamicFormVersionRepository.save(version);
            log.info("初始化示例表单完成");
        }

        if (processModelRepository.findByModelKey("LEAVE_PROCESS").isPresent()) {
            return;
        }

        String bpmnXml = buildSeedBpmn("LEAVE_PROCESS", "请假审批流程");
        Deployment deployment = repositoryService.createDeployment()
            .name("请假审批流程-v1")
            .addString("LEAVE_PROCESS-v1.bpmn20.xml", bpmnXml)
            .deploy();

        ProcessDefinition definition = repositoryService.createProcessDefinitionQuery()
            .deploymentId(deployment.getId())
            .singleResult();

        ProcessModel processModel = new ProcessModel();
        processModel.setModelKey("LEAVE_PROCESS");
        processModel.setModelName("请假审批流程");
        processModel.setDescription("系统初始化示例流程");
        processModel.setFormCode("LEAVE_FORM");
        processModel.setBpmnXml(bpmnXml);
        processModel.setDeploymentId(deployment.getId());
        processModel.setProcessDefinitionId(definition.getId());
        processModel.setProcessDefinitionKey(definition.getKey());
        processModel.setVersionNo(1);
        processModelRepository.save(processModel);
        log.info("初始化示例流程完成");
    }

    private void seedSampleWorkOrder() {
        if (workOrderRepository.count() > 0) {
            return;
        }
        StartWorkOrderRequest request = new StartWorkOrderRequest();
        request.setTitle("请假申请-张三");
        request.setProcessModelKey("LEAVE_PROCESS");

        Map<String, Object> formData = new HashMap<String, Object>();
        formData.put("reason", "家中有事");
        formData.put("days", 2);
        formData.put("startDate", "2026-03-03");
        request.setFormData(formData);
        request.setCcUsers(Arrays.asList("observer"));

        workOrderService.startWorkOrder("requester", request);
        log.info("初始化示例工单完成");
    }

    private String buildSeedBpmn(String processKey, String processName) {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        xml.append("<definitions xmlns=\"http://www.omg.org/spec/BPMN/20100524/MODEL\" ");
        xml.append("xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" ");
        xml.append("xmlns:flowable=\"http://flowable.org/bpmn\" ");
        xml.append("targetNamespace=\"http://www.example.com/workorder\">");
        xml.append("<process id=\"").append(processKey).append("\" name=\"").append(processName)
            .append("\" isExecutable=\"true\">");
        xml.append("<startEvent id=\"startEvent\" name=\"开始\"/>");

        xml.append("<userTask id=\"task_leader\" name=\"一级审批\" flowable:assignee=\"reviewer1\">");
        xml.append("<extensionElements>");
        xml.append("<flowable:taskListener event=\"create\" class=\"com.example.workorder.flowable.DefaultTaskCreateListener\"/>");
        xml.append("</extensionElements>");
        xml.append("</userTask>");

        xml.append("<exclusiveGateway id=\"gateway_after_leader\" name=\"一级审批结果\"/>");

        xml.append("<userTask id=\"task_finance\" name=\"二级审批\" flowable:assignee=\"reviewer2\">");
        xml.append("<extensionElements>");
        xml.append("<flowable:taskListener event=\"create\" class=\"com.example.workorder.flowable.DefaultTaskCreateListener\"/>");
        xml.append("</extensionElements>");
        xml.append("</userTask>");

        xml.append("<exclusiveGateway id=\"gateway_after_finance\" name=\"二级审批结果\"/>");
        xml.append("<endEvent id=\"end_approved\" name=\"审批通过\"/>");
        xml.append("<endEvent id=\"end_rejected\" name=\"审批驳回\"/>");

        xml.append("<sequenceFlow id=\"flow_start_leader\" sourceRef=\"startEvent\" targetRef=\"task_leader\"/>");
        xml.append("<sequenceFlow id=\"flow_leader_gateway\" sourceRef=\"task_leader\" targetRef=\"gateway_after_leader\"/>");

        xml.append("<sequenceFlow id=\"flow_leader_pass\" sourceRef=\"gateway_after_leader\" targetRef=\"task_finance\">");
        xml.append("<conditionExpression xsi:type=\"tFormalExpression\"><![CDATA[${approved}]]></conditionExpression>");
        xml.append("</sequenceFlow>");

        xml.append("<sequenceFlow id=\"flow_leader_reject\" sourceRef=\"gateway_after_leader\" targetRef=\"end_rejected\">");
        xml.append("<conditionExpression xsi:type=\"tFormalExpression\"><![CDATA[${!approved}]]></conditionExpression>");
        xml.append("</sequenceFlow>");

        xml.append("<sequenceFlow id=\"flow_finance_gateway\" sourceRef=\"task_finance\" targetRef=\"gateway_after_finance\"/>");

        xml.append("<sequenceFlow id=\"flow_finance_pass\" sourceRef=\"gateway_after_finance\" targetRef=\"end_approved\">");
        xml.append("<conditionExpression xsi:type=\"tFormalExpression\"><![CDATA[${approved}]]></conditionExpression>");
        xml.append("</sequenceFlow>");

        xml.append("<sequenceFlow id=\"flow_finance_reject\" sourceRef=\"gateway_after_finance\" targetRef=\"end_rejected\">");
        xml.append("<conditionExpression xsi:type=\"tFormalExpression\"><![CDATA[${!approved}]]></conditionExpression>");
        xml.append("</sequenceFlow>");

        xml.append("</process>");
        xml.append("</definitions>");
        return xml.toString();
    }
}
