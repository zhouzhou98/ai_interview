package com.zhou.interview.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class Knife4jConfig {

    @Value("${spring.application.name}")
    private String appName;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(
                        new Info()
                                .title(appName + "数据发布系统API")
                                .version("v1.0")
                                .description(appName + "数据发布系统")
                                .license(
                                        new License().name("Apache 2.0")
                                )
                                .contact(
                                        new Contact()
                                                .name("数据治理")
                                                .email("1404031711@qq.com")
                                )
                );


    }
}
