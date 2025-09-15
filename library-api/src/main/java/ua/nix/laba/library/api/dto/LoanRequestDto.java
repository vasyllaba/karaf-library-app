package ua.nix.laba.library.api.dto;

import java.util.UUID;

public class LoanRequestDto {
    private UUID bookId;
    private UUID readerId;

    public LoanRequestDto() {
    }

    public LoanRequestDto(UUID bookId, UUID readerId) {
        this.bookId = bookId;
        this.readerId = readerId;
    }

    public UUID getBookId() {
        return bookId;
    }

    public void setBookId(UUID bookId) {
        this.bookId = bookId;
    }

    public UUID getReaderId() {
        return readerId;
    }

    public void setReaderId(UUID readerId) {
        this.readerId = readerId;
    }
}
