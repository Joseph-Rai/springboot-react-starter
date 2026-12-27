package com.example.starter.domain.sample.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "샘플 생성 요청")
public record SampleCreateRequest(
        @Schema(description = "제목", example = "첫 번째 샘플")
        @NotBlank(message = "제목은 필수입니다.")
        @Size(max = 200, message = "제목은 200자 이하여야 합니다.")
        String title,

        @Schema(description = "내용", example = "본문 내용")
        @Size(max = 2000, message = "내용은 2000자 이하여야 합니다.")
        String content
) {
}
