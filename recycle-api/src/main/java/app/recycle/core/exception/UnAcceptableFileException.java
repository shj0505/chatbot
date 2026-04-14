package app.recycle.core.exception;

import lombok.Getter;

/**
 * 파일 업로드 시 Validation 에 위배될 때 발생하는 커스텀 RuntimeException
 */
@Getter
public class UnAcceptableFileException extends RuntimeException {

    private final String message;

    public UnAcceptableFileException(String message) {
        super(message);
        this.message = message;
    }
}
