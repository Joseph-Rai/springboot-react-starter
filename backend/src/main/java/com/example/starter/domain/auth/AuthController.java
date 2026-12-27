package com.example.starter.domain.auth;

import com.example.starter.common.response.ApiResponse;
import com.example.starter.domain.auth.dto.LoginRequest;
import com.example.starter.domain.auth.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Auth", description = "인증 (세션 기반 스켈레톤)")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "로그인", description = "세션에 로그인 사용자를 저장한다. (데모 계정은 README 참고)")
    @PostMapping("/login")
    public ApiResponse<UserResponse> login(@Valid @RequestBody LoginRequest request,
                                           HttpServletRequest httpRequest) {
        // getSession(true): 로그인 성공 시 새 세션을 만들고 JSESSIONID 쿠키로 유지한다.
        return ApiResponse.ok(authService.login(request, httpRequest.getSession(true)));
    }

    @Operation(summary = "로그아웃", description = "현재 세션을 무효화한다.")
    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            authService.logout(session);
        }
        return ApiResponse.ok();
    }

    @Operation(summary = "내 정보 조회", description = "로그인하지 않았으면 401(UNAUTHORIZED) 을 반환한다.")
    @GetMapping("/me")
    public ApiResponse<UserResponse> me(HttpServletRequest httpRequest) {
        return ApiResponse.ok(authService.getCurrentUser(httpRequest.getSession(false)));
    }
}
