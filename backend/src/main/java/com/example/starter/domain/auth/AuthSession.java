package com.example.starter.domain.auth;

/**
 * 세션 기반 인증 스켈레톤에서 사용하는 세션 속성 키.
 * Spring Security / JWT 로 교체하면 이 상수도 함께 정리한다.
 */
public final class AuthSession {

    public static final String USER_KEY = "AUTH_USER";

    private AuthSession() {
    }
}
