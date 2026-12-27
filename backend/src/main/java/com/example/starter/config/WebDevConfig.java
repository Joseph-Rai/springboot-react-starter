package com.example.starter.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 로컬 개발(dev) 전용 CORS 설정.
 *
 * <p>로컬 개발에서는 보통 Vite 프록시(/api → http://localhost:8080)를 사용하므로 브라우저 입장에서는
 * 같은 출처(5173) 요청이 되어 CORS 가 필요 없다. 이 설정은 프론트를 프록시 없이 띄우거나
 * 다른 도구에서 8080 으로 직접 호출할 때를 위한 개발 편의 설정이다.
 *
 * <p>운영(단일 서버 배포)에서는 프론트와 API 가 같은 출처(8080)에서 서빙되므로 CORS 가 필요 없고,
 * 이 클래스는 dev 프로필에서만 활성화된다.
 */
@Configuration
@Profile("dev")
public class WebDevConfig implements WebMvcConfigurer {

    private static final String[] DEV_ORIGINS = {
            "http://localhost:5173",
            "http://127.0.0.1:5173"
    };

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(DEV_ORIGINS)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
