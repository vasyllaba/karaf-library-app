package ua.nix.laba.library.api.exception;

public class EntityNotFoundException extends LibraryException {
    public EntityNotFoundException(String message) {
        super(message, "ENTITY_NOT_FOUND", 404);
    }
}
