package com.example.starter.common.response;

import com.example.starter.common.exception.ErrorCode;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/**
 * 모든 API 가 공통으로 감싸 내려주는 응답 래퍼.
 *
 * <pre>
 * 성공: { "success": true,  "data": {...}, "message": "OK", "code": null, "timestamp": "..." }
 * 실패: { "success": false, "data": null,  "message": "...", "code": "COMMON_404", "timestamp": "..." }
 * </pre>
 *
 * <p>프론트엔드({@code src/api/client.ts})도 같은 모양을 전제로 인터셉터에서 에러를 정규화한다.
 */
@Schema(description = "공통 API 응답 래퍼")
public record ApiResponse<T>(
        @Schema(description = "성공 여부", example = "true")
        boolean success,

        @Schema(description = "응답 데이터")
        T data,

        @Schema(description = "성공/오류 메시지", example = "OK")
        String message,

        @Schema(description = "오류 코드 (성공 시 null)", example = "COMMON_404")
        String code,

        @Schema(description = "응답 시각")
        LocalDateTime timestamp
) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, "OK", null, LocalDateTime.now());
    }

    public static ApiResponse<Void> ok() {
        return new ApiResponse<>(true, null, "OK", null, LocalDateTime.now());
    }

    public static <T> ApiResponse<T> error(ErrorCode errorCode) {
        return error(errorCode, errorCode.getMessage());
    }

    public static <T> ApiResponse<T> error(ErrorCode errorCode, String message) {
        return new ApiResponse<>(false, null, message, errorCode.getCode(), LocalDateTime.now());
    }
}
