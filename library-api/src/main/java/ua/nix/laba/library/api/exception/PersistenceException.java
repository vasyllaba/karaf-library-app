package ua.nix.laba.library.api.exception;

public class PersistenceException extends LibraryException {
  public PersistenceException(String message) {
    super(message, "PERSISTENCE_ERROR", 500);
  }

  public PersistenceException(String message, Throwable cause) {
    super(message, cause, "PERSISTENCE_ERROR", 500);
  }
}
