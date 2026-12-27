package com.example.starter.domain.sample.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 커서 기반 페이지 응답.
 *
 * <p>offset 페이지네이션 대신 "마지막으로 받은 ID(cursor) 보다 작은 데이터 N건" 을 조회하는 방식이다.
 * INSERT/DELETE 가 잦아도 페이지가 밀리거나 중복/누락되지 않고, 깊은 페이지에서도 인덱스 범위 스캔으로
 * 일정한 성능을 낸다.
 *
 * @param content    현재 페이지 데이터
 * @param nextCursor 다음 페이지 요청의 {@code cursor} 파라미터 값 (현재 페이지 마지막 항목의 ID)
 * @param hasNext    다음 페이지 존재 여부
 * @param size       적용된 페이지 크기
 */
@Schema(description = "커서 기반 페이지 응답")
public record CursorPageResponse<T>(
        @Schema(description = "현재 페이지 데이터")
        List<T> content,

        @Schema(description = "다음 페이지 요청 시 cursor 파라미터로 전달할 값 (마지막 항목 ID)", example = "2")
        Long nextCursor,

        @Schema(description = "다음 페이지 존재 여부", example = "true")
        boolean hasNext,

        @Schema(description = "페이지 크기", example = "20")
        int size
) {
}
