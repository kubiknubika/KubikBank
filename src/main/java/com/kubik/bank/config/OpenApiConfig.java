package com.kubik.bank.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI kubikBankOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("KubikBank API")
                        .description("Enterprise Transaction Banking System")
                        .version("1.0"))
                // Добавляем сервер "/" (относительный путь). 
                // Это заставит Swagger использовать текущий домен браузера.
                .servers(List.of(new Server().url("/").description("Default Server")));
    }
}