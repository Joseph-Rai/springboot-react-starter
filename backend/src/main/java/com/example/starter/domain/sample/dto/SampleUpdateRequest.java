package com.example.starter.domain.sample.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "샘플 수정 요청")
public record SampleUpdateRequest(
        @Schema(description = "제목", example = "수정된 샘플")
        @NotBlank(message = "제목은 필수입니다.")
        @Size(max = 200, message = "제목은 200자 이하여야 합니다.")
        String title,

        @Schema(description = "내용", example = "수정된 본문 내용")
        @Size(max = 2000, message = "내용은 2000자 이하여야 합니다.")
        String content
) {
}
