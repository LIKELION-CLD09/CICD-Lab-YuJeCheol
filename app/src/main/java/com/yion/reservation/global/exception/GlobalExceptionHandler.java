package com.yion.reservation.global.exception;

import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.yion.reservation.global.http.ApiResponse;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;

/**
 * 전역 예외 처리 (모든 예외를 공통 응답 봉투로 변환)
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 도메인/비즈니스 예외 처리
     */
    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ApiResponse<Void>> handleBaseException(BaseException e) {
        return ResponseEntity
                .status(e.getHttpStatus())
                .body(ApiResponse.error(e.getCode(), e.getMessage()));
    }

    /**
     * `@Valid` 요청 바디/쿼리 객체 검증 실패 (필드 오류 + 클래스 레벨 글로벌 오류 모두 포함)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<List<ValidationFieldError>>> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e
    ) {
        List<ValidationFieldError> fieldErrors = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::toFieldError)
                .toList();

        List<ValidationFieldError> globalErrors = e.getBindingResult()
                .getGlobalErrors()
                .stream()
                .map(error -> new ValidationFieldError(error.getObjectName(), null, error.getDefaultMessage()))
                .toList();

        List<ValidationFieldError> errors = Stream.concat(fieldErrors.stream(), globalErrors.stream()).toList();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("VALIDATION_ERROR", "요청 값이 올바르지 않습니다.", errors));
    }

    /**
     * `@Validated` 메서드 파라미터 검증 실패
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<List<ValidationFieldError>>> handleConstraintViolation(
            ConstraintViolationException e
    ) {
        List<ValidationFieldError> errors = e.getConstraintViolations()
                .stream()
                .map(violation -> {
                    String path = violation.getPropertyPath().toString();
                    String field = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
                    Object value = sanitizeValue(field, violation.getInvalidValue());
                    return new ValidationFieldError(field, value, violation.getMessage());
                })
                .toList();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("VALIDATION_ERROR", "요청 값이 올바르지 않습니다.", errors));
    }

    /**
     * JSON 파싱, 날짜 형식, Enum 매핑 실패
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleHttpMessageNotReadable(
            HttpMessageNotReadableException e
    ) {
        log.debug("요청 본문 파싱 실패: {}", e.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("VALIDATION_ERROR", "요청 본문 또는 데이터 형식이 올바르지 않습니다."));
    }

    /**
     * 쿼리 파라미터/경로 변수 타입·Enum 변환 실패
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<List<ValidationFieldError>>> handleTypeMismatch(
            MethodArgumentTypeMismatchException e
    ) {
        String field = e.getName();
        Object value = sanitizeValue(field, e.getValue());
        List<ValidationFieldError> errors = List.of(
                new ValidationFieldError(field, value, "요청 값의 형식이 올바르지 않습니다.")
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("VALIDATION_ERROR", "요청 값이 올바르지 않습니다.", errors));
    }

    /**
     * 필수 쿼리 파라미터 누락
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<List<ValidationFieldError>>> handleMissingParam(
            MissingServletRequestParameterException e
    ) {
        List<ValidationFieldError> errors = List.of(
                new ValidationFieldError(e.getParameterName(), null, "필수 파라미터가 누락되었습니다.")
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("VALIDATION_ERROR", "요청 값이 올바르지 않습니다.", errors));
    }

    /**
     * 존재하지 않는 엔드포인트 요청 (404)
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNoResourceFound(NoResourceFoundException e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("NOT_FOUND", "요청한 경로를 찾을 수 없습니다."));
    }

    /**
     * 지원하지 않는 HTTP 메서드 요청 (405)
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(ApiResponse.error("METHOD_NOT_ALLOWED", "지원하지 않는 HTTP 메서드입니다."));
    }

    /**
     * 지원하지 않는 Content-Type 요청 (415)
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException e) {
        return ResponseEntity
                .status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .body(ApiResponse.error("UNSUPPORTED_MEDIA_TYPE", "지원하지 않는 Content-Type입니다."));
    }

    /**
     * Spring Security 메서드 인가 거부 (403)
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException e) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error("ACCESS_DENIED", "접근 권한이 없습니다."));
    }

    /**
     * 처리되지 않은 서버 내부 예외 (클라이언트에 상세 원인 미노출)
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpectedException(Exception e) {
        log.error("처리되지 않은 예외 발생", e);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("INTERNAL_SERVER_ERROR", "서버 내부 오류가 발생했습니다."));
    }

    private ValidationFieldError toFieldError(FieldError fieldError) {
        String field = fieldError.getField();
        Object safeValue = sanitizeValue(field, fieldError.getRejectedValue());
        String reason = fieldError.isBindingFailure()
                ? "요청 값의 형식이 올바르지 않습니다."
                : fieldError.getDefaultMessage();
        return new ValidationFieldError(field, safeValue, reason);
    }

    private Object sanitizeValue(String field, Object value) {
        if (field == null) {
            return value;
        }
        String lower = field.toLowerCase(Locale.ROOT);
        if (lower.contains("password") || lower.contains("token") || lower.contains("secret")) {
            return null;
        }
        return value;
    }

    /**
     * DB 유니크/무결성 제약 조건 위반 (409)
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrityViolation(DataIntegrityViolationException e) {
        log.warn("데이터 무결성 제약 위반: {}", e.getMessage());
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ApiResponse.error("DATA_CONFLICT", "이미 존재하는 데이터이거나 무결성 제약을 위반했습니다."));
    }

    public record ValidationFieldError(
            String field,
            Object value,
            String reason
    ) {
    }
}