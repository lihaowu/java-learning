package com.github.lihaowu.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 文档配置：/swagger-ui/index.html 查看接口，/v3/api-docs 获取 JSON。
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI javaLearningOpenApi() {
        return new OpenAPI().info(new Info()
                .title("java-learning API")
                .version("1.0.0")
                .description("Spring Boot 3 学习项目接口文档"));
    }
}
