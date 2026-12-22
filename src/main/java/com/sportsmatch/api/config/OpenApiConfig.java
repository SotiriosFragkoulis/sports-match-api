package com.sportsmatch.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI sportsMatchOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Sports Match API")
                        .description(
                                "REST API for managing sports matches and their betting odds."
                        )
                        .version("1.0.0"));
    }
}