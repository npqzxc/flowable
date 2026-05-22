package com.example.workorder.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class FormCreateRequest {

    @NotBlank(message = "表单编码不能为空")
    @Size(max = 64, message = "表单编码长度不能超过64")
    private String formCode;

    @NotBlank(message = "表单名称不能为空")
    @Size(max = 128, message = "表单名称长度不能超过128")
    private String formName;

    @Size(max = 512, message = "描述长度不能超过512")
    private String description;

    @NotBlank(message = "表单Schema不能为空")
    private String schemaJson;

    public String getFormCode() {
        return formCode;
    }

    public void setFormCode(String formCode) {
        this.formCode = formCode;
    }

    public String getFormName() {
        return formName;
    }

    public void setFormName(String formName) {
        this.formName = formName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSchemaJson() {
        return schemaJson;
    }

    public void setSchemaJson(String schemaJson) {
        this.schemaJson = schemaJson;
    }
}
