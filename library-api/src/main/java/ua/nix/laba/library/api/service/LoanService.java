package ua.nix.laba.library.api.service;

import ua.nix.laba.library.api.entity.Loan;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface LoanService {
    Loan createLoan(UUID bookId, UUID readerId);
    Loan returnBook(UUID bookId, UUID readerId);
    List<Loan> getLoansByReader(UUID readerId);
    List<Loan> getLoansByBook(UUID bookId);
    int updateOverdueLoans(LocalDate date);
}
