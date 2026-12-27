package com.example.starter.domain.sample.dto;

import com.example.starter.domain.sample.Sample;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "샘플 응답")
public record SampleResponse(
        @Schema(description = "샘플 ID", example = "1")
        Long id,

        @Schema(description = "제목", example = "첫 번째 샘플")
        String title,

        @Schema(description = "내용", example = "본문 내용")
        String content,

        @Schema(description = "등록일시")
        LocalDateTime inputDt,

        @Schema(description = "수정일시")
        LocalDateTime timeStamp
) {

    public static SampleResponse from(Sample sample) {
        return new SampleResponse(
                sample.getId(),
                sample.getTitle(),
                sample.getContent(),
                sample.getInputDt(),
                sample.getTimeStamp()
        );
    }
}
