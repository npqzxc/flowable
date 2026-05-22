package com.example.workorder.dto;

import java.util.List;
import java.util.Map;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class StartWorkOrderRequest {

    @NotBlank(message = "工单标题不能为空")
    @Size(max = 128, message = "工单标题长度不能超过128")
    private String title;

    @NotBlank(message = "流程编码不能为空")
    private String processModelKey;

    @NotNull(message = "表单数据不能为空")
    private Map<String, Object> formData;

    private List<String> ccUsers;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getProcessModelKey() {
        return processModelKey;
    }

    public void setProcessModelKey(String processModelKey) {
        this.processModelKey = processModelKey;
    }

    public Map<String, Object> getFormData() {
        return formData;
    }

    public void setFormData(Map<String, Object> formData) {
        this.formData = formData;
    }

    public List<String> getCcUsers() {
        return ccUsers;
    }

    public void setCcUsers(List<String> ccUsers) {
        this.ccUsers = ccUsers;
    }
}
