package com.example.starter.config;

import com.example.starter.domain.auth.AuthSession;
import com.example.starter.domain.auth.dto.UserResponse;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * JPA Auditing 설정.
 *
 * <p>{@code @CreatedBy} / {@code @LastModifiedBy} 에 들어갈 사용자 ID 를 {@link AuditorAware} 로 공급한다.
 * 현재 스켈레톤은 HttpSession 기반 인증을 사용하므로 세션의 로그인 사용자(AUTH_USER)를 꺼내고,
 * 로그인 정보가 없거나 배치처럼 요청 컨텍스트가 없으면 "system" 을 기록한다.
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
public class JpaAuditConfig {

    @Bean
    public AuditorAware<String> auditorAware() {
        return () -> {
            // 1) Spring Security 를 붙인 경우: SecurityContext 를 우선 조회한다.
            // Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            // if (authentication != null && authentication.isAuthenticated()
            //         && !(authentication instanceof AnonymousAuthenticationToken)) {
            //     return Optional.of(authentication.getName());
            // }

            // 2) 현재 스켈레톤(HttpSession 기반 인증): 세션에서 로그인 사용자를 꺼낸다.
            RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
            if (attributes instanceof ServletRequestAttributes servletAttributes) {
                HttpSession session = servletAttributes.getRequest().getSession(false);
                if (session != null && session.getAttribute(AuthSession.USER_KEY) instanceof UserResponse user) {
                    return Optional.of(user.username());
                }
            }

            // 3) 배치/스케줄러처럼 HTTP 요청이 없는 컨텍스트
            return Optional.of("system");
        };
    }
}
