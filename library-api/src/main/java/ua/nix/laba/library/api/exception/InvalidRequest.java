package ua.nix.laba.library.api.exception;

public class InvalidRequest extends LibraryException {
    public InvalidRequest(String message) {
        super(message, "INVALID_REQUEST", 400);
    }
}
