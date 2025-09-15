package ua.nix.laba.library.api.entity;

import ua.nix.laba.library.api.constants.LoanStatus;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public class Loan {
    private UUID id;
    private UUID bookId;
    private UUID readerId;
    private LocalDate loanDate;
    private LocalDate returnDate;
    private LoanStatus status;

    public Loan() {
    }

    public Loan(UUID id, UUID bookId, UUID readerId, LocalDate loanDate, LocalDate returnDate, LoanStatus status) {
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

    public LoanStatus getStatus() {
        return status;
    }

    public void setStatus(LoanStatus status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        Loan loan = (Loan) object;
        return Objects.equals(id, loan.id) && Objects.equals(bookId, loan.bookId)
                && Objects.equals(readerId, loan.readerId) && Objects.equals(loanDate, loan.loanDate)
                && Objects.equals(returnDate, loan.returnDate) && status == loan.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, bookId, readerId, loanDate, returnDate, status);
    }

    @Override
    public String toString() {
        return "Loan{" +
            "id=" + id +
            ", bookId=" + bookId +
            ", readerId=" + readerId +
            ", loanDate=" + loanDate +
            ", returnDate=" + returnDate +
            ", status=" + status +
            '}';
    }
}
