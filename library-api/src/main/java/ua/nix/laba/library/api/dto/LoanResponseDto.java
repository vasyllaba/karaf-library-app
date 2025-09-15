package ua.nix.laba.library.api.dto;

import java.time.LocalDate;
import java.util.UUID;

public class LoanResponseDto {
    private UUID id;
    private UUID bookId;
    private UUID readerId;
    private LocalDate loanDate;
    private LocalDate returnDate;
    private String status;

    public LoanResponseDto() {
    }

    public LoanResponseDto(UUID id, UUID bookId, UUID readerId, LocalDate loanDate,
                           LocalDate returnDate, String status) {
        this.id = id;
        this.bookId = bookId;
        this.readerId = readerId;
        this.loanDate = loanDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public void setLoanDate(LocalDate loanDate) {
        this.loanDate = loanDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}