package com.example.workorder.dto;

import javax.validation.constraints.NotBlank;

public class FormVersionCreateRequest {

    @NotBlank(message = "表单Schema不能为空")
    private String schemaJson;

    public String getSchemaJson() {
        return schemaJson;
    }

    public void setSchemaJson(String schemaJson) {
        this.schemaJson = schemaJson;
    }
}
