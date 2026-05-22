package com.example.workorder.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.ProcessDefinition;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.workorder.dto.ProcessDeployRequest;
import com.example.workorder.entity.DynamicForm;
import com.example.workorder.entity.ProcessModel;
import com.example.workorder.exception.BusinessException;
import com.example.workorder.repository.DynamicFormRepository;
import com.example.workorder.repository.ProcessModelRepository;
import com.example.workorder.service.ProcessService;
import com.example.workorder.service.UserContextService;

@Service
public class ProcessServiceImpl implements ProcessService {

    private final ProcessModelRepository processModelRepository;
    private final DynamicFormRepository dynamicFormRepository;
    private final RepositoryService repositoryService;
    private final UserContextService userContextService;

    public ProcessServiceImpl(
        ProcessModelRepository processModelRepository,
        DynamicFormRepository dynamicFormRepository,
        RepositoryService repositoryService,
        UserContextService userContextService
    ) {
        this.processModelRepository = processModelRepository;
        this.dynamicFormRepository = dynamicFormRepository;
        this.repositoryService = repositoryService;
        this.userContextService = userContextService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> deploy(String operator, ProcessDeployRequest request) {
        userContextService.requireAdmin(operator);

        DynamicForm form = dynamicFormRepository.findByFormCode(request.getFormCode())
            .orElseThrow(() -> new BusinessException("绑定表单不存在"));

        ProcessModel model = processModelRepository.findByModelKey(request.getModelKey()).orElse(null);
        int newVersion = model == null ? 1 : model.getVersionNo() + 1;

        String resourceName = request.getModelKey() + "-v" + newVersion + ".bpmn20.xml";
        Deployment deployment = repositoryService.createDeployment()
            .name(request.getModelName() + "-v" + newVersion)
            .addString(resourceName, request.getBpmnXml())
            .deploy();

        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
            .deploymentId(deployment.getId())
            .latestVersion()
            .singleResult();

        if (processDefinition == null) {
            throw new BusinessException("流程部署失败，未生成流程定义");
        }

        ProcessModel persist = model == null ? new ProcessModel() : model;
        persist.setModelKey(request.getModelKey());
        persist.setModelName(request.getModelName());
        persist.setDescription(request.getDescription());
        persist.setFormCode(form.getFormCode());
        persist.setBpmnXml(request.getBpmnXml());
        persist.setDeploymentId(deployment.getId());
        persist.setProcessDefinitionId(processDefinition.getId());
        persist.setProcessDefinitionKey(processDefinition.getKey());
        persist.setVersionNo(newVersion);
        ProcessModel saved = processModelRepository.save(persist);

        return toMap(saved);
    }

    @Override
    public List<Map<String, Object>> list() {
        return processModelRepository.findAll(Sort.by(Sort.Direction.DESC, "updatedAt"))
            .stream()
            .map(this::toMap)
            .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> detail(String modelKey) {
        ProcessModel model = processModelRepository.findByModelKey(modelKey)
            .orElseThrow(() -> new BusinessException("流程模型不存在"));
        return toMap(model);
    }

    private Map<String, Object> toMap(ProcessModel model) {
        Map<String, Object> item = new HashMap<String, Object>();
        item.put("id", model.getId());
        item.put("modelKey", model.getModelKey());
        item.put("modelName", model.getModelName());
        item.put("description", model.getDescription());
        item.put("formCode", model.getFormCode());
        item.put("deploymentId", model.getDeploymentId());
        item.put("processDefinitionId", model.getProcessDefinitionId());
        item.put("processDefinitionKey", model.getProcessDefinitionKey());
        item.put("versionNo", model.getVersionNo());
        item.put("bpmnXml", model.getBpmnXml());
        item.put("createdAt", model.getCreatedAt());
        item.put("updatedAt", model.getUpdatedAt());
        return item;
    }
}
