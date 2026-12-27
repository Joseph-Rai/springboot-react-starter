package com.example.starter.domain.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "로그인 요청")
public record LoginRequest(
        @Schema(description = "로그인 아이디", example = "demo")
        @NotBlank(message = "아이디는 필수입니다.")
        String username,

        @Schema(description = "비밀번호 (데모 계정 비밀번호는 README 참고)")
        @NotBlank(message = "비밀번호는 필수입니다.")
        String password
) {
}
