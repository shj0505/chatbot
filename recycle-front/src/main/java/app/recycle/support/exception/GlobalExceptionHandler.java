package app.recycle.support.exception;

import app.recycle.core.exception.AlreadyExistItemException;
import app.recycle.core.exception.AlreadyExistsRoleException;
import app.recycle.core.exception.NoMatchingURIException;
import app.recycle.core.exception.NonRemovableItemException;
import app.recycle.core.exception.UnAcceptableFileException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 전역 예외 처리기
 * - API 요청(/api/**): JSON 응답
 * - Web 요청: 에러 페이지로 이동
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AlreadyExistItemException.class)
    public Object handleAlreadyExistItemException(AlreadyExistItemException e, HttpServletRequest request) {
        log.warn("AlreadyExistItemException: {}", e.getMessage());
        return handleException(request, HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(AlreadyExistsRoleException.class)
    public Object handleAlreadyExistsRoleException(AlreadyExistsRoleException e, HttpServletRequest request) {
        log.warn("AlreadyExistsRoleException: {}", e.getMessage());
        return handleException(request, HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(NoMatchingURIException.class)
    public Object handleNoMatchingURIException(NoMatchingURIException e, HttpServletRequest request) {
        log.warn("NoMatchingURIException: {}", e.getMessage());
        return handleException(request, HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(NonRemovableItemException.class)
    public Object handleNonRemovableItemException(NonRemovableItemException e, HttpServletRequest request) {
        log.warn("NonRemovableItemException: {}", e.getMessage());
        return handleException(request, HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(UnAcceptableFileException.class)
    public Object handleUnAcceptableFileException(UnAcceptableFileException e, HttpServletRequest request) {
        log.warn("UnAcceptableFileException: {}", e.getMessage());
        return handleException(request, HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Object handleHttpMessageNotReadableException(HttpMessageNotReadableException e, HttpServletRequest request) {
        log.warn("HttpMessageNotReadableException: {}", e.getMessage());
        String message = "요청 본문(Body)이 누락되었거나 형식이 올바르지 않습니다.";
        if (e.getMessage() != null && e.getMessage().contains("Required request body is missing")) {
            message = "요청 본문(Body)이 필요합니다. JSON 형식으로 전송해주세요.";
        }
        return handleException(request, HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
        log.warn("MethodArgumentNotValidException: {}", e.getMessage());

        if (isApiRequest(request)) {
            List<Map<String, String>> fieldErrors = new ArrayList<>();
            e.getBindingResult().getFieldErrors().forEach(error -> {
                Map<String, String> fieldError = new HashMap<>();
                fieldError.put("field", error.getField());
                fieldError.put("message", error.getDefaultMessage());
                fieldErrors.add(fieldError);
            });

            Map<String, Object> body = new HashMap<>();
            body.put("timestamp", LocalDateTime.now());
            body.put("status", HttpStatus.BAD_REQUEST.value());
            body.put("error", HttpStatus.BAD_REQUEST.getReasonPhrase());
            body.put("message", "입력값 검증에 실패했습니다.");
            body.put("fieldErrors", fieldErrors);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
        }

        return createErrorView(HttpStatus.BAD_REQUEST, "입력값 검증에 실패했습니다.");
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Object handleMissingServletRequestParameterException(MissingServletRequestParameterException e, HttpServletRequest request) {
        log.warn("MissingServletRequestParameterException: {}", e.getMessage());
        String message = String.format("필수 파라미터 '%s'이(가) 누락되었습니다.", e.getParameterName());
        return handleException(request, HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Object handleIllegalArgumentException(IllegalArgumentException e, HttpServletRequest request) {
        log.warn("IllegalArgumentException: {}", e.getMessage());
        return handleException(request, HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Object handleException(Exception e, HttpServletRequest request) {
        log.error("Unexpected error occurred", e);
        return handleException(request, HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다.");
    }

    /**
     * 요청 타입에 따라 JSON 또는 HTML 응답 반환
     */
    private Object handleException(HttpServletRequest request, HttpStatus status, String message) {
        if (isApiRequest(request)) {
            return buildJsonResponse(status, message);
        }
        return createErrorView(status, message);
    }

    /**
     * API 요청 여부 판단
     * - /api/** 경로
     * - Accept 헤더가 application/json
     * - Content-Type이 application/json
     */
    private boolean isApiRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String accept = request.getHeader("Accept");
        String contentType = request.getContentType();

        // /api/** 경로는 API 요청
        if (uri != null && uri.startsWith("/api/")) {
            return true;
        }

        // Accept 헤더가 JSON인 경우
        if (accept != null && accept.contains(MediaType.APPLICATION_JSON_VALUE)) {
            return true;
        }

        // Content-Type이 JSON인 경우
        if (contentType != null && contentType.contains(MediaType.APPLICATION_JSON_VALUE)) {
            return true;
        }

        return false;
    }

    /**
     * JSON 에러 응답 생성
     */
    private ResponseEntity<Map<String, Object>> buildJsonResponse(HttpStatus status, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }

    /**
     * HTML 에러 페이지 생성
     */
    private ModelAndView createErrorView(HttpStatus status, String message) {
        ModelAndView mav = new ModelAndView("error/error");
        mav.addObject("status", status.value());
        mav.addObject("error", status.getReasonPhrase());
        mav.addObject("message", message);
        mav.addObject("timestamp", LocalDateTime.now());
        mav.setStatus(status);
        return mav;
    }
}
