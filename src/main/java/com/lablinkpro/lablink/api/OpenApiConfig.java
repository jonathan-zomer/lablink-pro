package com.lablinkpro.lablink.api;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI labLinkOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LabLink Pro API")
                        .version("1.0.0")
                        .description("Middleware API for ingesting, parsing, and querying HL7 laboratory analyzer messages."));
    }
}
