package com.example.starter.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc OpenAPI 3 기본 설정.
 * Swagger UI: {@code http://localhost:8080/swagger-ui.html}
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI starterOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Spring Boot + React Starter API")
                        .description("공통 감사/Soft Delete BaseEntity, 멀티 DataSource 스켈레톤, 전역 예외, "
                                + "API 버저닝(/api/v1)을 담은 실무형 스타터 API 문서")
                        .version("v1"))
                .components(new Components()
                        // 현재 인증 방식은 HttpSession(JSESSIONID 쿠키)이다.
                        // JWT(Bearer) 로 교체하면 SecurityScheme.Type.HTTP / scheme "bearer" 로 바꾼다.
                        .addSecuritySchemes("sessionAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.COOKIE)
                                .name("JSESSIONID")));
    }
}
