package com.example.workorder.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI workorderOpenApi() {
        return new OpenAPI().info(new Info()
            .title("工单管理系统 API")
            .description("表单管理、流程部署、工单审批一体化接口")
            .version("v1.0.0")
            .contact(new Contact().name("Workorder Team")));
    }
}
