package app.recycle.support.exception;

import app.recycle.core.exception.BusinessException;
import app.recycle.core.exception.ErrorCode;

public class EntityNotFoundException extends BusinessException {

    public EntityNotFoundException(ErrorCode errorCode) {
        super(errorCode);
    }

    public EntityNotFoundException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public static EntityNotFoundException of(ErrorCode errorCode) {
        return new EntityNotFoundException(errorCode);
    }

    public static EntityNotFoundException adminNotFound() {
        return new EntityNotFoundException(ErrorCode.ADMIN_NOT_FOUND);
    }

    public static EntityNotFoundException roleNotFound() {
        return new EntityNotFoundException(ErrorCode.ROLE_NOT_FOUND);
    }

    public static EntityNotFoundException privilegeNotFound() {
        return new EntityNotFoundException(ErrorCode.PRIVILEGE_NOT_FOUND);
    }

    public static EntityNotFoundException uriNotFound() {
        return new EntityNotFoundException(ErrorCode.URI_NOT_FOUND);
    }

    public static EntityNotFoundException uiCodeNotFound() {
        return new EntityNotFoundException(ErrorCode.UICODE_NOT_FOUND);
    }

    public static EntityNotFoundException userNotFound() {
        return new EntityNotFoundException(ErrorCode.USER_NOT_FOUND);
    }

    public static EntityNotFoundException fileNotFound() {
        return new EntityNotFoundException(ErrorCode.FILE_NOT_FOUND);
    }
}
