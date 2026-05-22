package com.example.workorder.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class ProcessDeployRequest {

    @NotBlank(message = "流程编码不能为空")
    @Size(max = 64, message = "流程编码长度不能超过64")
    private String modelKey;

    @NotBlank(message = "流程名称不能为空")
    @Size(max = 128, message = "流程名称长度不能超过128")
    private String modelName;

    @Size(max = 512, message = "描述长度不能超过512")
    private String description;

    @NotBlank(message = "绑定表单编码不能为空")
    @Size(max = 64, message = "表单编码长度不能超过64")
    private String formCode;

    @NotBlank(message = "BPMN XML不能为空")
    private String bpmnXml;

    public String getModelKey() {
        return modelKey;
    }

    public void setModelKey(String modelKey) {
        this.modelKey = modelKey;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFormCode() {
        return formCode;
    }

    public void setFormCode(String formCode) {
        this.formCode = formCode;
    }

    public String getBpmnXml() {
        return bpmnXml;
    }

    public void setBpmnXml(String bpmnXml) {
        this.bpmnXml = bpmnXml;
    }
}
