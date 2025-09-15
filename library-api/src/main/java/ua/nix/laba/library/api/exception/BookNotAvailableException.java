package ua.nix.laba.library.api.exception;

public class BookNotAvailableException extends LibraryException {
    public BookNotAvailableException(String message) {
        super(message, "BOOK_NOT_AVAILABLE",  409);
    }
}
