package app.recycle.core.exception;

public class NonRemovableItemException extends BusinessException {

    public NonRemovableItemException(ErrorCode errorCode) {
        super(errorCode);
    }

    public NonRemovableItemException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public NonRemovableItemException(String message) {
        super(ErrorCode.NON_REMOVABLE_ITEM, message);
    }
}
