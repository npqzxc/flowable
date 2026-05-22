package com.example.workorder.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.workorder.dto.FormCreateRequest;
import com.example.workorder.dto.FormVersionCreateRequest;
import com.example.workorder.entity.DynamicForm;
import com.example.workorder.entity.DynamicFormVersion;
import com.example.workorder.exception.BusinessException;
import com.example.workorder.repository.DynamicFormRepository;
import com.example.workorder.repository.DynamicFormVersionRepository;
import com.example.workorder.service.FormService;
import com.example.workorder.service.UserContextService;

@Service
public class FormServiceImpl implements FormService {

    private final DynamicFormRepository dynamicFormRepository;
    private final DynamicFormVersionRepository dynamicFormVersionRepository;
    private final UserContextService userContextService;

    public FormServiceImpl(
        DynamicFormRepository dynamicFormRepository,
        DynamicFormVersionRepository dynamicFormVersionRepository,
        UserContextService userContextService
    ) {
        this.dynamicFormRepository = dynamicFormRepository;
        this.dynamicFormVersionRepository = dynamicFormVersionRepository;
        this.userContextService = userContextService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createForm(String operator, FormCreateRequest request) {
        userContextService.requireAdmin(operator);
        if (dynamicFormRepository.existsByFormCode(request.getFormCode())) {
            throw new BusinessException("表单编码已存在");
        }

        DynamicForm form = new DynamicForm();
        form.setFormCode(request.getFormCode());
        form.setFormName(request.getFormName());
        form.setDescription(request.getDescription());
        form.setLatestVersion(1);
        DynamicForm savedForm = dynamicFormRepository.save(form);

        DynamicFormVersion version = new DynamicFormVersion();
        version.setForm(savedForm);
        version.setVersionNo(1);
        version.setSchemaJson(request.getSchemaJson());
        version.setPublished(true);
        dynamicFormVersionRepository.save(version);

        return getFormDetail(savedForm.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> addFormVersion(String operator, Long formId, FormVersionCreateRequest request) {
        userContextService.requireAdmin(operator);
        DynamicForm form = dynamicFormRepository.findById(formId)
            .orElseThrow(() -> new BusinessException("表单不存在"));

        Integer newVersion = form.getLatestVersion() + 1;
        DynamicFormVersion version = new DynamicFormVersion();
        version.setForm(form);
        version.setVersionNo(newVersion);
        version.setSchemaJson(request.getSchemaJson());
        version.setPublished(true);
        dynamicFormVersionRepository.save(version);

        form.setLatestVersion(newVersion);
        dynamicFormRepository.save(form);
        return getFormDetail(form.getId());
    }

    @Override
    public List<Map<String, Object>> listForms() {
        List<DynamicForm> forms = dynamicFormRepository.findAll(Sort.by(Sort.Direction.DESC, "updatedAt"));
        return forms.stream().map(this::toSimpleForm).collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getFormDetail(Long formId) {
        DynamicForm form = dynamicFormRepository.findById(formId)
            .orElseThrow(() -> new BusinessException("表单不存在"));
        List<DynamicFormVersion> versions = dynamicFormVersionRepository.findByFormOrderByVersionNoDesc(form);

        Map<String, Object> result = toSimpleForm(form);
        List<Map<String, Object>> versionItems = new ArrayList<Map<String, Object>>();
        for (DynamicFormVersion version : versions) {
            Map<String, Object> item = new HashMap<String, Object>();
            item.put("id", version.getId());
            item.put("versionNo", version.getVersionNo());
            item.put("schemaJson", version.getSchemaJson());
            item.put("published", version.getPublished());
            item.put("createdAt", version.getCreatedAt());
            versionItems.add(item);
        }
        result.put("versions", versionItems);
        return result;
    }

    @Override
    public Map<String, Object> getLatestByCode(String formCode) {
        DynamicForm form = dynamicFormRepository.findByFormCode(formCode)
            .orElseThrow(() -> new BusinessException("表单不存在"));
        DynamicFormVersion version = dynamicFormVersionRepository.findFirstByFormOrderByVersionNoDesc(form)
            .orElseThrow(() -> new BusinessException("表单版本不存在"));

        Map<String, Object> result = toSimpleForm(form);
        result.put("latestSchemaJson", version.getSchemaJson());
        result.put("latestVersionId", version.getId());
        return result;
    }

    private Map<String, Object> toSimpleForm(DynamicForm form) {
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("id", form.getId());
        result.put("formCode", form.getFormCode());
        result.put("formName", form.getFormName());
        result.put("description", form.getDescription());
        result.put("latestVersion", form.getLatestVersion());
        result.put("createdAt", form.getCreatedAt());
        result.put("updatedAt", form.getUpdatedAt());
        return result;
    }
}
