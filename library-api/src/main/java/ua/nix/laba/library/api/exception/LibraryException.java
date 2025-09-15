package ua.nix.laba.library.api.exception;

public class LibraryException extends RuntimeException {
    private final String errorCode;
    private final int httpStatus;

    public LibraryException(String message) {
        this(message, "LIBRARY_ERROR", 500);
    }

    public LibraryException(String message, Throwable cause) {
        this(message, cause, "LIBRARY_ERROR", 500);
    }

    public LibraryException(String message, String errorCode, int httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    public LibraryException(String message, Throwable cause, String errorCode, int httpStatus) {
        super(message, cause);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}
