package com.example.starter.domain.auth;

import com.example.starter.common.exception.BusinessException;
import com.example.starter.common.exception.ErrorCode;
import com.example.starter.domain.auth.dto.LoginRequest;
import com.example.starter.domain.auth.dto.UserResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

/**
 * 로그인 / 로그아웃 / 내 정보 조회 스켈레톤.
 *
 * <p>[스켈레톤] 실제 서비스에서는 아래 데모 계정 비교를
 * UserRepository 조회 + PasswordEncoder.matches(...) 로 교체한다.
 * 인증 방식도 Spring Security(세션 또는 JWT) 로 갈아끼우면 되고, API 계약은 그대로 유지할 수 있다.
 */
@Service
public class AuthService {

    private static final String DEMO_USERNAME = "demo";
    private static final String DEMO_PASSWORD = "demo1234";
    private static final UserResponse DEMO_USER = new UserResponse(1L, DEMO_USERNAME, "데모 사용자");

    public UserResponse login(LoginRequest request, HttpSession session) {
        if (!DEMO_USERNAME.equals(request.username()) || !DEMO_PASSWORD.equals(request.password())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }
        session.setAttribute(AuthSession.USER_KEY, DEMO_USER);
        return DEMO_USER;
    }

    public UserResponse getCurrentUser(HttpSession session) {
        if (session != null && session.getAttribute(AuthSession.USER_KEY) instanceof UserResponse user) {
            return user;
        }
        throw new BusinessException(ErrorCode.UNAUTHORIZED);
    }

    public void logout(HttpSession session) {
        session.invalidate();
    }
}
