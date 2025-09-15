package ua.nix.laba.library.persistence.dao.impl;

import com.datastax.driver.core.BatchStatement;
import com.datastax.driver.core.BoundStatement;
import com.datastax.driver.core.PreparedStatement;
import com.datastax.driver.core.ResultSet;
import com.datastax.driver.core.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.nix.laba.library.api.dao.LoanDao;
import ua.nix.laba.library.api.entity.Loan;
import ua.nix.laba.library.persistence.config.CassandraConfig;
import ua.nix.laba.library.persistence.util.CassandraUtil;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static ua.nix.laba.library.persistence.util.CassandraUtil.isSuccessOrThrow;

public class LoanDaoImpl implements LoanDao {
    private static final Logger LOGGER = LoggerFactory.getLogger(LoanDaoImpl.class);

    private CassandraConfig cassandraConfig;

    private PreparedStatement insertLoanByReader;
    private PreparedStatement insertLoanByBook;
    private PreparedStatement insertLoanByReturnDate;
    private PreparedStatement updateLoanByReader;
    private PreparedStatement updateLoanByBook;
    private PreparedStatement updateLoanByReturnDate;
    private PreparedStatement selectLoansByReader;
    private PreparedStatement selectLoansByBook;
    private PreparedStatement selectLoansByDate;

    public void init() {
        Session session = cassandraConfig.getSession();

        insertLoanByReader = session.prepare(
                "INSERT INTO loans_by_reader (reader_id, loan_date, id, book_id, return_date, status) VALUES (?, ?, ?, ?, ?, ?)");
        insertLoanByBook = session.prepare(
                "INSERT INTO loans_by_book (book_id, loan_date, id, reader_id, return_date, status) VALUES (?, ?, ?, ?, ?, ?)");
        insertLoanByReturnDate = session.prepare(
                "INSERT INTO loans_by_return_date(return_date, id, status, book_id, reader_id, loan_date) VALUES (?, ?, ?, ?, ?, ?)");

        updateLoanByReader = session.prepare(
                "UPDATE loans_by_reader SET status = ? WHERE reader_id = ? AND loan_date = ? AND id = ?");
        updateLoanByBook = session.prepare(
                "UPDATE loans_by_book SET status = ? WHERE book_id = ? AND loan_date = ? AND id = ?");
        updateLoanByReturnDate = session.prepare(
                "UPDATE loans_by_return_date SET status = ? WHERE return_date = ? AND id = ?");

        selectLoansByReader = session.prepare("SELECT * FROM loans_by_reader WHERE reader_id = ?");
        selectLoansByBook = session.prepare("SELECT * FROM loans_by_book WHERE book_id = ?");
        selectLoansByDate = session.prepare("SELECT * FROM loans_by_return_date WHERE return_date = ?");

        LOGGER.info("LoanDaoImpl initialized with prepared statements");
    }

    @Override
    public void save(Loan loan) {
        BoundStatement insertLoanByReaderBoundStatement = insertLoanByReader.bind(
                loan.getReaderId(),
                CassandraUtil.toCassandraDate(loan.getLoanDate()),
                loan.getId(),
                loan.getBookId(),
                CassandraUtil.toCassandraDate(loan.getReturnDate()),
                loan.getStatus().toString());

        BoundStatement insertLoanByBookBoundStatement = insertLoanByBook.bind(
                loan.getBookId(),
                CassandraUtil.toCassandraDate(loan.getLoanDate()),
                loan.getId(),
                loan.getReaderId(),
                CassandraUtil.toCassandraDate(loan.getReturnDate()),
                loan.getStatus().toString());

        BoundStatement insertLoanByReturnDateBoundStatement = insertLoanByReturnDate.bind(
                CassandraUtil.toCassandraDate(loan.getReturnDate()),
                loan.getId(),
                loan.getStatus().toString(),
                loan.getBookId(),
                loan.getReaderId(),
                CassandraUtil.toCassandraDate(loan.getLoanDate()));

        BatchStatement batch = new BatchStatement(BatchStatement.Type.UNLOGGED)
                .add(insertLoanByReaderBoundStatement)
                .add(insertLoanByBookBoundStatement)
                .add(insertLoanByReturnDateBoundStatement);

        isSuccessOrThrow(cassandraConfig.getSession().execute(batch));
        LOGGER.debug("Loan saved: {}", loan.getId());
    }

    @Override
    public List<Loan> findByReaderId(UUID readerId) {
        LOGGER.debug("Finding loans by reader id: {}", readerId);

        ResultSet result = cassandraConfig.getSession()
                .execute(selectLoansByReader.bind(readerId));

        return result.all()
                .stream()
                .map(CassandraUtil::mapRowToLoan)
                .collect(Collectors.toList());
    }

    @Override
    public List<Loan> findByBookId(UUID bookId) {
        LOGGER.debug("Finding loans by book id: {}", bookId);

        ResultSet result = cassandraConfig.getSession()
                .execute(selectLoansByBook.bind(bookId));

        return result.all()
                .stream()
                .map(CassandraUtil::mapRowToLoan)
                .collect(Collectors.toList());
    }

    @Override
    public List<Loan> findByReturnDate(LocalDate date) {
        LOGGER.debug("Finding loans by date: {}", date);

        ResultSet result = cassandraConfig.getSession()
                .execute(selectLoansByDate.bind((CassandraUtil.toCassandraDate(date))));

        return result.all()
                .stream()
                .map(CassandraUtil::mapRowToLoan)
                .collect(Collectors.toList());
    }

    @Override
    public void update(Loan loan) {
        BoundStatement updateLoanByReaderBoundStatement = updateLoanByReader.bind(
                loan.getStatus().toString(),
                loan.getReaderId(),
                CassandraUtil.toCassandraDate(loan.getLoanDate()),
                loan.getId());

        BoundStatement updateLoanByBookBoundStatement = updateLoanByBook.bind(
                loan.getStatus().toString(),
                loan.getBookId(),
                CassandraUtil.toCassandraDate(loan.getLoanDate()),
                loan.getId());

        BoundStatement updateLoanByReturnDateBoundStatement = updateLoanByReturnDate.bind(
                loan.getStatus().toString(),
                CassandraUtil.toCassandraDate(loan.getReturnDate()),
                loan.getId()
        );

        BatchStatement batch = new BatchStatement(BatchStatement.Type.UNLOGGED)
                .add(updateLoanByReaderBoundStatement)
                .add(updateLoanByBookBoundStatement)
                .add(updateLoanByReturnDateBoundStatement);

        isSuccessOrThrow(cassandraConfig.getSession().execute(batch));

        LOGGER.debug("Updated loan: {}", loan.getId());
    }

    public void setCassandraConfig(CassandraConfig cassandraConfig) {
        this.cassandraConfig = cassandraConfig;
    }
}
