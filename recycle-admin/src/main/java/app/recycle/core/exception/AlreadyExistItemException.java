package app.recycle.core.exception;

public class AlreadyExistItemException extends BusinessException {

    public AlreadyExistItemException(ErrorCode errorCode) {
        super(errorCode);
    }

    public AlreadyExistItemException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public AlreadyExistItemException(String message) {
        super(ErrorCode.ALREADY_EXIST_ITEM, message);
    }
}
