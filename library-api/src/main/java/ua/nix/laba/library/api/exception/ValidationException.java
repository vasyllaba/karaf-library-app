package ua.nix.laba.library.api.exception;

public class ValidationException extends LibraryException {
    public ValidationException(String message) {
        super(message, "VALIDATION_ERROR", 400);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause, "VALIDATION_ERROR", 400);
    }
}
