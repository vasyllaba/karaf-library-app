package ua.nix.laba.library.api.dao;

import ua.nix.laba.library.api.entity.Loan;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface LoanDao {
    void save(Loan loan);
    List<Loan> findByReaderId(UUID readerId);
    List<Loan> findByBookId(UUID bookId);
    List<Loan> findByReturnDate(LocalDate date);
    void update(Loan loan);
}
