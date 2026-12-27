package com.example.starter.common.exception;

/**
 * 비즈니스 규칙 위반을 나타내는 예외.
 * {@link GlobalExceptionHandler} 가 {@link ErrorCode} 의 HTTP 상태와 코드로 변환해 공통 응답을 내려준다.
 */
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
