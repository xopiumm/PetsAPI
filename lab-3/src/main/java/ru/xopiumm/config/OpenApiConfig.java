package ru.xopiumm.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.servers.Server;

import java.util.List;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("xopiumm pets API")
                        .version("1.0")
                        .description("REST API для учёта хвостатых")
                        .contact(new Contact()
                                .name("xopiumm")
                                .url("https://github.com/xopiumm")))
                .servers(List.of(new Server().url("http://localhost:8080").description("local")));
    }
}
