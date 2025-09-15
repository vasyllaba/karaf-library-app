package ua.nix.laba.library.persistence.dao.impl;

import com.datastax.driver.core.BatchStatement;
import com.datastax.driver.core.BoundStatement;
import com.datastax.driver.core.PreparedStatement;
import com.datastax.driver.core.ResultSet;
import com.datastax.driver.core.Row;
import com.datastax.driver.core.Session;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.nix.laba.library.api.constants.LoanStatus;
import ua.nix.laba.library.api.entity.Loan;
import ua.nix.laba.library.api.exception.PersistenceException;
import ua.nix.laba.library.persistence.config.CassandraConfig;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanDaoImplTest {

    @Mock
    private CassandraConfig cassandraConfig;

    @Mock
    private Session session;

    @Mock
    private PreparedStatement preparedStatement;

    @Mock
    private BoundStatement boundStatement;

    @Mock
    private ResultSet resultSet;

    @Mock
    private Row row;

    private LoanDaoImpl loanDao;
    private Loan testLoan;

    @BeforeEach
    void setUp() {
        loanDao = new LoanDaoImpl();
        loanDao.setCassandraConfig(cassandraConfig);

        testLoan = new Loan();
        testLoan.setId(UUID.randomUUID());
        testLoan.setBookId(UUID.randomUUID());
        testLoan.setReaderId(UUID.randomUUID());
        testLoan.setLoanDate(LocalDate.of(2024, 1, 15));
        testLoan.setReturnDate(LocalDate.of(2024, 2, 15));
        testLoan.setStatus(LoanStatus.ACTIVE);

        when(cassandraConfig.getSession()).thenReturn(session);
        when(session.prepare(anyString())).thenReturn(preparedStatement);
        lenient().when(preparedStatement.bind(any())).thenReturn(boundStatement);
        lenient().when(preparedStatement.bind(any(), any())).thenReturn(boundStatement);
        lenient().when(preparedStatement.bind(any(), any(), any())).thenReturn(boundStatement);
        lenient().when(preparedStatement.bind(any(), any(), any(), any())).thenReturn(boundStatement);
        lenient().when(preparedStatement.bind(any(), any(), any(), any(), any())).thenReturn(boundStatement);
        lenient().when(preparedStatement.bind(any(), any(), any(), any(), any(), any())).thenReturn(boundStatement);

        lenient().when(session.execute(any(BatchStatement.class))).thenReturn(resultSet);
        lenient().when(session.execute(any(BoundStatement.class))).thenReturn(resultSet);
        lenient().when(resultSet.wasApplied()).thenReturn(true);

        loanDao.init();
    }

    @Test
    void testInit() {
        verify(session, times(9)).prepare(anyString());
    }

    @Test
    void testSave_Success() {
        loanDao.save(testLoan);

        verify(session).execute(any(BatchStatement.class));
    }

    @Test
    void testFindByReaderId() {
        UUID readerId = testLoan.getReaderId();
        setupRowMock();
        when(resultSet.all()).thenReturn(List.of(row));

        List<Loan> result = loanDao.findByReaderId(readerId);

        assertNotNull(result);
        assertEquals(1, result.size());
        Loan foundLoan = result.get(0);
        assertEquals(testLoan.getId(), foundLoan.getId());
        assertEquals(testLoan.getReaderId(), foundLoan.getReaderId());
        assertEquals(testLoan.getBookId(), foundLoan.getBookId());
        assertEquals(testLoan.getLoanDate(), foundLoan.getLoanDate());
        assertEquals(testLoan.getReturnDate(), foundLoan.getReturnDate());
        assertEquals(testLoan.getStatus(), foundLoan.getStatus());

        verify(session).execute(any(BoundStatement.class));
    }

    @Test
    void testFindByReaderId_EmptyResult() {
        UUID readerId = UUID.randomUUID();
        when(resultSet.all()).thenReturn(Collections.emptyList());

        List<Loan> result = loanDao.findByReaderId(readerId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(session).execute(any(BoundStatement.class));
    }

    @Test
    void testFindByBookId() {
        UUID bookId = testLoan.getBookId();
        setupRowMock();
        when(resultSet.all()).thenReturn(List.of(row));

        List<Loan> result = loanDao.findByBookId(bookId);

        assertNotNull(result);
        assertEquals(1, result.size());
        Loan foundLoan = result.get(0);
        assertEquals(testLoan.getId(), foundLoan.getId());
        assertEquals(testLoan.getBookId(), foundLoan.getBookId());
        assertEquals(testLoan.getReaderId(), foundLoan.getReaderId());
        assertEquals(testLoan.getStatus(), foundLoan.getStatus());

        verify(session).execute(any(BoundStatement.class));
    }

    @Test
    void testFindByBookId_EmptyResult() {
        UUID bookId = UUID.randomUUID();
        when(resultSet.all()).thenReturn(Collections.emptyList());

        List<Loan> result = loanDao.findByBookId(bookId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(session).execute(any(BoundStatement.class));
    }

    @Test
    void testFindByReturnDate() {
        LocalDate returnDate = testLoan.getReturnDate();
        setupRowMock();
        when(resultSet.all()).thenReturn(List.of(row));

        List<Loan> result = loanDao.findByReturnDate(returnDate);

        assertNotNull(result);
        assertEquals(1, result.size());
        Loan foundLoan = result.get(0);
        assertEquals(testLoan.getId(), foundLoan.getId());
        assertEquals(testLoan.getReturnDate(), foundLoan.getReturnDate());
        assertEquals(testLoan.getStatus(), foundLoan.getStatus());

        verify(session).execute(any(BoundStatement.class));
    }

    @Test
    void testFindByReturnDate_EmptyResult() {
        LocalDate returnDate = LocalDate.of(2025, 12, 31);
        when(resultSet.all()).thenReturn(Collections.emptyList());

        List<Loan> result = loanDao.findByReturnDate(returnDate);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(session).execute(any(BoundStatement.class));
    }

    @Test
    void testUpdate_Success() {
        loanDao.update(testLoan);

        verify(session).execute(any(BatchStatement.class));
    }

    @Test
    void testSave_BatchFailure() {
        when(resultSet.wasApplied()).thenReturn(false);

        assertThrows(PersistenceException.class, () -> loanDao.save(testLoan));
    }

    @Test
    void testUpdate_BatchFailure() {
        when(resultSet.wasApplied()).thenReturn(false);

        assertThrows(PersistenceException.class, () -> loanDao.update(testLoan));
    }

    @Test
    void testFindByReaderId_WithReturnedStatus() {
        testLoan.setStatus(LoanStatus.RETURNED);
        setupRowMockWithStatus(LoanStatus.RETURNED);
        when(resultSet.all()).thenReturn(List.of(row));

        List<Loan> result = loanDao.findByReaderId(testLoan.getReaderId());

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(LoanStatus.RETURNED, result.get(0).getStatus());
    }

    @Test
    void testFindByReaderId_WithOverdueStatus() {
        testLoan.setStatus(LoanStatus.OVERDUE);
        setupRowMockWithStatus(LoanStatus.OVERDUE);
        when(resultSet.all()).thenReturn(List.of(row));

        List<Loan> result = loanDao.findByReaderId(testLoan.getReaderId());

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(LoanStatus.OVERDUE, result.get(0).getStatus());
    }

    private void setupRowMock() {
        setupRowMockWithStatus(testLoan.getStatus());
    }

    private void setupRowMockWithStatus(LoanStatus status) {
        com.datastax.driver.core.LocalDate loanCassandraDate =
            com.datastax.driver.core.LocalDate.fromYearMonthDay(2024, 1, 15);
        com.datastax.driver.core.LocalDate returnCassandraDate =
            com.datastax.driver.core.LocalDate.fromYearMonthDay(2024, 2, 15);

        when(row.getUUID("id")).thenReturn(testLoan.getId());
        when(row.getUUID("book_id")).thenReturn(testLoan.getBookId());
        when(row.getUUID("reader_id")).thenReturn(testLoan.getReaderId());
        when(row.getDate("loan_date")).thenReturn(loanCassandraDate);
        when(row.getDate("return_date")).thenReturn(returnCassandraDate);
        when(row.getString("status")).thenReturn(status.getValue());
    }
}
