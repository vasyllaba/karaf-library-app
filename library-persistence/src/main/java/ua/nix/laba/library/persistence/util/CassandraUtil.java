package ua.nix.laba.library.persistence.util;

import com.datastax.driver.core.ResultSet;
import com.datastax.driver.core.Row;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.nix.laba.library.api.constants.LoanStatus;
import ua.nix.laba.library.api.entity.Book;
import ua.nix.laba.library.api.entity.Loan;
import ua.nix.laba.library.api.entity.Reader;
import ua.nix.laba.library.api.exception.PersistenceException;

public final class CassandraUtil {
    private static final Logger LOGGER = LoggerFactory.getLogger(CassandraUtil.class);

    private CassandraUtil() {
    }

    public static java.time.LocalDate toLocalDate(com.datastax.driver.core.LocalDate cassandraDate) {
        if (cassandraDate == null) {
            return null;
        }
        return java.time.LocalDate.of(cassandraDate.getYear(), cassandraDate.getMonth(), cassandraDate.getDay());
    }

    public static com.datastax.driver.core.LocalDate toCassandraDate(java.time.LocalDate localDate) {
        if (localDate == null) {
            return null;
        }
        return com.datastax.driver.core.LocalDate.fromYearMonthDay(
                localDate.getYear(),
                localDate.getMonthValue(),
                localDate.getDayOfMonth()
        );
    }

    public static Book mapRowToBook(Row row) {
        LOGGER.debug("Starting mapping row to Book object.");
        if (row == null) {
            LOGGER.warn("Attempted to map a null row to Book. Returning null.");
            return null;
        }

        Book book = new Book();
        book.setId(row.getColumnDefinitions().contains("id") ? row.getUUID("id") : row.getUUID("book_id"));
        book.setTitle(row.getString("title"));
        book.setAuthor(row.getString("author"));
        book.setIsbn(row.getString("isbn"));
        book.setAvailable(row.getBool("available"));

        LOGGER.debug("Finished mapping row to Book object, bookId: {}", book.getId());
        return book;
    }

    public static Reader mapRowToReader(Row row) {
        if (row == null) {
            return null;
        }

        Reader reader = new Reader();
        reader.setId(row.getColumnDefinitions().contains("id") ? row.getUUID("id") : row.getUUID("reader_id"));
        reader.setName(row.getString("name"));
        reader.setEmail(row.getString("email"));
        reader.setRegistrationDate(toLocalDate(row.getDate("registration_date")));

        return reader;
    }

    public static Loan mapRowToLoan(Row row) {
        if (row == null) {
            return null;
        }

        Loan loan = new Loan();
        loan.setId(row.getUUID("id"));
        loan.setBookId(row.getUUID("book_id"));
        loan.setReaderId(row.getUUID("reader_id"));
        loan.setLoanDate(toLocalDate(row.getDate("loan_date")));
        loan.setReturnDate(toLocalDate(row.getDate("return_date")));

        String statusStr = row.getString("status");
        if (statusStr != null) {
            loan.setStatus(LoanStatus.fromValue(statusStr));
        }

        return loan;
    }

    public static void isSuccessOrThrow(ResultSet rs) {
        if (rs.wasApplied()) {
            return;
        }
        LOGGER.error("Batch is not successful, database consistency problem. Rolling back transaction required.");
        throw new PersistenceException("Batch is not successful");
    }
}
