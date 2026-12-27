package com.example.starter.domain.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "로그인 사용자 정보")
public record UserResponse(
        @Schema(description = "사용자 ID", example = "1")
        Long id,

        @Schema(description = "로그인 아이디", example = "demo")
        String username,

        @Schema(description = "표시 이름", example = "데모 사용자")
        String name
) {
}
