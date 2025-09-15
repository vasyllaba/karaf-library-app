package ua.nix.laba.library.api.exception;

public class InvalidLoanOperationException extends LibraryException {
    public InvalidLoanOperationException(String message) {
        super(message, "INVALID_LOAN_OPERATION", 409);
    }
}
