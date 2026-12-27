package com.example.starter.config;

import java.util.concurrent.TimeUnit;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 단일 서버 배포(backend jar 하나로 React SPA 까지 서빙)를 위한 웹 MVC 설정.
 *
 * <ul>
 *   <li>정적 리소스: Vite {@code build.outDir} 로 {@code src/main/resources/static} 에 직접 생성된 산출물을 서빙한다.</li>
 *   <li>{@link SpaRoutingInterceptor}: API/문서/정적 파일이 아닌 GET 요청을 {@code /index.html} 로 포워딩한다.</li>
 * </ul>
 *
 * 개발 전용 CORS 설정은 {@link WebDevConfig}(@Profile("dev"))로 분리되어 있다.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final SpaRoutingInterceptor spaRoutingInterceptor;

    public WebConfig(SpaRoutingInterceptor spaRoutingInterceptor) {
        this.spaRoutingInterceptor = spaRoutingInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // /api, /swagger-ui, /v3/api-docs, 정적 확장자 제외 여부는
        // SpaRoutingInterceptor.preHandle 안에서 한 곳으로 관리한다.
        registry.addInterceptor(spaRoutingInterceptor)
                .addPathPatterns("/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Vite 가 만든 해시 자산(/assets/**)은 오래 캐시한다.
        registry.addResourceHandler("/assets/**")
                .addResourceLocations("classpath:/static/assets/")
                .setCacheControl(CacheControl.maxAge(365, TimeUnit.DAYS).cachePublic().immutable());

        // index.html 등 나머지 정적 리소스는 캐시하지 않아 새 배포가 즉시 반영되게 한다.
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .setCacheControl(CacheControl.noCache());
    }
}
