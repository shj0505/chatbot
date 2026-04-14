package app.recycle.support.exception;

import app.recycle.core.exception.AlreadyExistItemException;
import app.recycle.core.exception.BusinessException;
import app.recycle.core.exception.ErrorCode;
import app.recycle.core.exception.ErrorResponse;
import app.recycle.core.exception.NonRemovableItemException;
import app.recycle.core.exception.UnAcceptableFileException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDateTime;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @Value("${app.error.show-details:false}")
    private boolean showErrorDetails;

    /**
     * BusinessException 처리 (통합 비즈니스 예외)
     */
    @ExceptionHandler(BusinessException.class)
    public Object handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.warn("BusinessException: {} - {}", e.getErrorCode().getCode(), e.getMessage());
        ErrorCode errorCode = e.getErrorCode();
        return handleError(request, HttpStatus.valueOf(errorCode.getStatus()), errorCode, e.getMessage(), e);
    }

    /**
     * @Valid 검증 실패 처리 (JSON RequestBody)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
        log.warn("Validation failed: {}", e.getMessage());
        if (isApiRequest(request)) {
            ErrorResponse response = ErrorResponse.of(ErrorCode.INVALID_INPUT_VALUE, e.getBindingResult());
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
        }
        return buildHtmlResponse(HttpStatus.BAD_REQUEST, "입력값 검증에 실패했습니다.", e);
    }

    /**
     * @Valid 검증 실패 처리 (Form 데이터)
     */
    @ExceptionHandler(BindException.class)
    public Object handleBindException(BindException e, HttpServletRequest request) {
        log.warn("Bind failed: {}", e.getMessage());
        if (isApiRequest(request)) {
            ErrorResponse response = ErrorResponse.of(ErrorCode.INVALID_INPUT_VALUE, e.getBindingResult());
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
        }
        return buildHtmlResponse(HttpStatus.BAD_REQUEST, "입력값 검증에 실패했습니다.", e);
    }

    /**
     * 타입 변환 실패 처리
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Object handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        log.warn("Type mismatch: {} - {}", e.getName(), e.getValue());
        String message = String.format("'%s' 파라미터의 값 '%s'이(가) 올바르지 않습니다.", e.getName(), e.getValue());
        return handleError(request, HttpStatus.BAD_REQUEST, ErrorCode.INVALID_INPUT_VALUE, message, e);
    }

    /**
     * HTTP 메서드 불일치 처리
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Object handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
        log.warn("Method not supported: {}", e.getMessage());
        return handleError(request, HttpStatus.METHOD_NOT_ALLOWED, ErrorCode.METHOD_NOT_ALLOWED, e.getMessage(), e);
    }

    // ==================== 기존 커스텀 예외 (하위 호환성 유지) ====================

    @ExceptionHandler(AlreadyExistItemException.class)
    public Object handleAlreadyExistItemException(AlreadyExistItemException e, HttpServletRequest request) {
        log.warn("AlreadyExistItemException: {}", e.getMessage());
        return handleError(request, HttpStatus.CONFLICT, e.getErrorCode(), e.getMessage(), e);
    }

    @ExceptionHandler(AlreadyExistsRoleException.class)
    public Object handleAlreadyExistsRoleException(AlreadyExistsRoleException e, HttpServletRequest request) {
        log.warn("AlreadyExistsRoleException: {}", e.getMessage());
        return handleError(request, HttpStatus.CONFLICT, ErrorCode.ROLE_ALREADY_EXISTS, e.getMessage(), e);
    }

    @ExceptionHandler(NoMatchingURIException.class)
    public Object handleNoMatchingURIException(NoMatchingURIException e, HttpServletRequest request) {
        log.warn("NoMatchingURIException: {}", e.getMessage());
        return handleError(request, HttpStatus.NOT_FOUND, ErrorCode.URI_NOT_FOUND, e.getMessage(), e);
    }

    @ExceptionHandler(NonRemovableItemException.class)
    public Object handleNonRemovableItemException(NonRemovableItemException e, HttpServletRequest request) {
        log.warn("NonRemovableItemException: {}", e.getMessage());
        return handleError(request, HttpStatus.BAD_REQUEST, e.getErrorCode(), e.getMessage(), e);
    }

    @ExceptionHandler(UnAcceptableFileException.class)
    public Object handleUnAcceptableFileException(UnAcceptableFileException e, HttpServletRequest request) {
        log.warn("UnAcceptableFileException: {}", e.getMessage());
        return handleError(request, HttpStatus.BAD_REQUEST, ErrorCode.FILE_NOT_ACCEPTABLE, e.getMessage(), e);
    }

    /**
     * 모든 예외의 최종 처리
     */
    @ExceptionHandler(Exception.class)
    public Object handleException(Exception e, HttpServletRequest request) {
        log.error("Unexpected error occurred", e);
        String message = showErrorDetails ? e.getMessage() : "서버 내부 오류가 발생했습니다.";
        return handleError(request, HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.INTERNAL_SERVER_ERROR, message, e);
    }

    // ==================== Private Methods ====================

    private Object handleError(HttpServletRequest request, HttpStatus status, ErrorCode errorCode, String message, Exception e) {
        if (isApiRequest(request)) {
            return buildJsonResponse(status, errorCode, message, e);
        }
        return buildHtmlResponse(status, message, e);
    }

    private boolean isApiRequest(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        String contentType = request.getContentType();
        String uri = request.getRequestURI();

        // API 경로 패턴 확인
        if (uri.startsWith("/api/") || uri.startsWith("/v1/")) {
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

        // XHR 요청인 경우 (AJAX)
        String xRequestedWith = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equals(xRequestedWith)) {
            return true;
        }

        return false;
    }

    private ResponseEntity<ErrorResponse> buildJsonResponse(HttpStatus status, ErrorCode errorCode, String message, Exception e) {
        ErrorResponse response;

        if (errorCode != null) {
            response = ErrorResponse.of(errorCode, message != null ? message : errorCode.getMessage());
        } else {
            response = ErrorResponse.of(status.value(), "E" + status.value(), message);
        }

        return ResponseEntity.status(status).body(response);
    }

    private ModelAndView buildHtmlResponse(HttpStatus status, String message, Exception e) {
        ModelAndView mav = new ModelAndView();

        // 특정 에러 코드용 템플릿이 있는지 확인 (500, 404, 403만 존재)
        String viewName = getErrorViewName(status.value());
        mav.setViewName(viewName);

        mav.addObject("status", status.value());
        mav.addObject("error", status.getReasonPhrase());
        mav.addObject("message", message);
        mav.addObject("timestamp", LocalDateTime.now());
        mav.addObject("showDetails", showErrorDetails);

        if (showErrorDetails && e != null) {
            mav.addObject("exception", e.getClass().getName());
            mav.addObject("trace", getStackTraceAsString(e));
        }

        mav.setStatus(status);
        return mav;
    }

    private String getErrorViewName(int statusCode) {
        // 전용 템플릿이 있는 상태 코드
        return switch (statusCode) {
            case 500, 404, 403 -> "error/" + statusCode;
            default -> "error/error"; // 그 외는 공통 에러 템플릿 사용
        };
    }

    private String getStackTraceAsString(Exception e) {
        StringBuilder sb = new StringBuilder();
        sb.append(e.toString()).append("\n");
        for (StackTraceElement element : e.getStackTrace()) {
            sb.append("\tat ").append(element.toString()).append("\n");
            if (sb.length() > 2000) {
                sb.append("\t... truncated");
                break;
            }
        }
        return sb.toString();
    }
}
