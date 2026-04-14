package app.recycle.core.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    // Common
    INVALID_INPUT_VALUE(400, "C001", "잘못된 입력값입니다"),
    ENTITY_NOT_FOUND(404, "C002", "데이터를 찾을 수 없습니다"),
    INTERNAL_SERVER_ERROR(500, "C003", "서버 오류가 발생했습니다"),
    METHOD_NOT_ALLOWED(405, "C004", "허용되지 않은 메서드입니다"),
    ACCESS_DENIED(403, "C005", "접근 권한이 없습니다"),
    ALREADY_EXIST_ITEM(409, "C006", "이미 존재하는 항목입니다"),
    NON_REMOVABLE_ITEM(400, "C007", "삭제할 수 없는 항목입니다"),

    // Admin
    ADMIN_NOT_FOUND(404, "A001", "관리자를 찾을 수 없습니다"),
    ADMIN_ALREADY_EXISTS(409, "A002", "이미 존재하는 관리자입니다"),
    ADMIN_LOGIN_ID_DUPLICATED(409, "A003", "이미 사용 중인 로그인 아이디입니다"),

    // Role
    ROLE_NOT_FOUND(404, "R001", "역할을 찾을 수 없습니다"),
    ROLE_ALREADY_EXISTS(409, "R002", "이미 존재하는 역할입니다"),

    // Privilege
    PRIVILEGE_NOT_FOUND(404, "P001", "권한을 찾을 수 없습니다"),
    PRIVILEGE_ALREADY_EXISTS(409, "P002", "이미 존재하는 권한입니다"),

    // Uri
    URI_NOT_FOUND(404, "U001", "URI를 찾을 수 없습니다"),
    URI_ALREADY_EXISTS(409, "U002", "이미 존재하는 URI입니다"),

    // UICode
    UICODE_NOT_FOUND(404, "UC001", "UI코드를 찾을 수 없습니다"),
    UICODE_ALREADY_EXISTS(409, "UC002", "이미 존재하는 UI코드입니다"),

    // User
    USER_NOT_FOUND(404, "US001", "사용자를 찾을 수 없습니다"),
    USER_ALREADY_EXISTS(409, "US002", "이미 존재하는 사용자입니다"),
    USER_EMAIL_DUPLICATED(409, "US003", "이미 사용 중인 이메일입니다"),

    // File
    FILE_NOT_FOUND(404, "F001", "파일을 찾을 수 없습니다"),
    FILE_UPLOAD_FAILED(500, "F002", "파일 업로드에 실패했습니다"),
    FILE_NOT_ACCEPTABLE(400, "F003", "허용되지 않는 파일 형식입니다"),

    // OperationLog
    OPERATION_LOG_NOT_FOUND(404, "OL001", "운영 로그를 찾을 수 없습니다");

    private final int status;
    private final String code;
    private final String message;
}
