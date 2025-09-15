package ua.nix.laba.library.core.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.nix.laba.library.api.constants.LoanStatus;
import ua.nix.laba.library.api.dao.BookDao;
import ua.nix.laba.library.api.dao.LoanDao;
import ua.nix.laba.library.api.dao.ReaderDao;
import ua.nix.laba.library.api.entity.Book;
import ua.nix.laba.library.api.entity.Loan;
import ua.nix.laba.library.api.entity.Reader;
import ua.nix.laba.library.api.events.BookEvent;
import ua.nix.laba.library.api.exception.BookNotAvailableException;
import ua.nix.laba.library.api.exception.EntityNotFoundException;
import ua.nix.laba.library.api.exception.InvalidLoanOperationException;
import ua.nix.laba.library.api.exception.ValidationException;
import ua.nix.laba.library.api.jms.ILibraryEventPublisher;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanServiceImplTest {

    @Mock
    private LoanDao loanDao;

    @Mock
    private BookDao bookDao;

    @Mock
    private ReaderDao readerDao;

    @Mock
    private ILibraryEventPublisher eventPublisher;

    private LoanServiceImpl loanService;
    private Book testBook;
    private Reader testReader;
    private Loan testLoan;

    @BeforeEach
    void setUp() {
        loanService = new LoanServiceImpl(loanDao, bookDao, readerDao);
        loanService.setEventPublisher(eventPublisher);

        testBook = new Book();
        testBook.setId(UUID.randomUUID());
        testBook.setTitle("Test Book");
        testBook.setAuthor("Test Author");
        testBook.setIsbn("978-0123456789");
        testBook.setAvailable(true);

        testReader = new Reader();
        testReader.setId(UUID.randomUUID());
        testReader.setName("Test Reader");
        testReader.setEmail("test@example.com");
        testReader.setRegistrationDate(LocalDate.of(2024, 1, 15));

        testLoan = new Loan();
        testLoan.setId(UUID.randomUUID());
        testLoan.setBookId(testBook.getId());
        testLoan.setReaderId(testReader.getId());
        testLoan.setLoanDate(LocalDate.now());
        testLoan.setReturnDate(LocalDate.now().plusDays(14));
        testLoan.setStatus(LoanStatus.ACTIVE);

        lenient().doNothing().when(loanDao).save(any(Loan.class));
        lenient().doNothing().when(loanDao).update(any(Loan.class));
        lenient().doNothing().when(bookDao).update(any(Book.class));
        lenient().doNothing().when(eventPublisher).publishLoanEvent(any(BookEvent.class));
        lenient().doNothing().when(eventPublisher).publishReturnEvent(any(BookEvent.class));
        lenient().doNothing().when(eventPublisher).publishLoanOverdueEvent(any(BookEvent.class));
    }

    @Test
    void testCreateLoan_Success() {
        when(bookDao.findById(testBook.getId())).thenReturn(Optional.of(testBook));
        when(readerDao.findById(testReader.getId())).thenReturn(Optional.of(testReader));

        Loan result = loanService.createLoan(testBook.getId(), testReader.getId());

        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals(testBook.getId(), result.getBookId());
        assertEquals(testReader.getId(), result.getReaderId());
        assertEquals(LoanStatus.ACTIVE, result.getStatus());
        assertNotNull(result.getLoanDate());
        assertNotNull(result.getReturnDate());

        ArgumentCaptor<Book> bookCaptor = ArgumentCaptor.forClass(Book.class);
        verify(bookDao).update(bookCaptor.capture());
        assertFalse(bookCaptor.getValue().isAvailable());

        verify(loanDao).save(any(Loan.class));

        verify(eventPublisher).publishLoanEvent(any(BookEvent.class));
    }

    @Test
    void testCreateLoan_NullBookId() {
        assertThrows(ValidationException.class, () -> loanService.createLoan(null, testReader.getId()));
        verify(loanDao, never()).save(any());
    }

    @Test
    void testCreateLoan_NullReaderId() {
        assertThrows(ValidationException.class, () -> loanService.createLoan(testBook.getId(), null));
        verify(loanDao, never()).save(any());
    }

    @Test
    void testCreateLoan_BookNotFound() {
        when(bookDao.findById(testBook.getId())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> loanService.createLoan(testBook.getId(), testReader.getId()));
        verify(loanDao, never()).save(any());
    }

    @Test
    void testCreateLoan_ReaderNotFound() {
        when(bookDao.findById(testBook.getId())).thenReturn(Optional.of(testBook));
        when(readerDao.findById(testReader.getId())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> loanService.createLoan(testBook.getId(), testReader.getId()));
        verify(loanDao, never()).save(any());
    }

    @Test
    void testCreateLoan_BookNotAvailable() {
        testBook.setAvailable(false);
        when(bookDao.findById(testBook.getId())).thenReturn(Optional.of(testBook));
        lenient().when(readerDao.findById(testReader.getId())).thenReturn(Optional.of(testReader));

        assertThrows(BookNotAvailableException.class, () -> loanService.createLoan(testBook.getId(), testReader.getId()));
        verify(loanDao, never()).save(any());
    }

    @Test
    void testReturnBook_Success() {
        when(bookDao.findById(testBook.getId())).thenReturn(Optional.of(testBook));
        when(readerDao.findById(testReader.getId())).thenReturn(Optional.of(testReader));
        when(loanDao.findByReaderId(testReader.getId())).thenReturn(List.of(testLoan));

        Loan result = loanService.returnBook(testBook.getId(), testReader.getId());

        assertNotNull(result);
        assertEquals(LoanStatus.RETURNED, result.getStatus());
        assertNotNull(result.getReturnDate());

        ArgumentCaptor<Book> bookCaptor = ArgumentCaptor.forClass(Book.class);
        verify(bookDao).update(bookCaptor.capture());
        assertTrue(bookCaptor.getValue().isAvailable());

        verify(loanDao).update(any(Loan.class));

        verify(eventPublisher).publishReturnEvent(any(BookEvent.class));
    }

    @Test
    void testReturnBook_NullBookId() {
        assertThrows(ValidationException.class, () -> loanService.returnBook(null, testReader.getId()));
        verify(loanDao, never()).update(any());
    }

    @Test
    void testReturnBook_NullReaderId() {
        assertThrows(ValidationException.class, () -> loanService.returnBook(testBook.getId(), null));
        verify(loanDao, never()).update(any());
    }

    @Test
    void testReturnBook_BookNotFound() {
        when(bookDao.findById(testBook.getId())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> loanService.returnBook(testBook.getId(), testReader.getId()));
        verify(loanDao, never()).update(any());
    }

    @Test
    void testReturnBook_ReaderNotFound() {
        when(bookDao.findById(testBook.getId())).thenReturn(Optional.of(testBook));
        when(readerDao.findById(testReader.getId())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> loanService.returnBook(testBook.getId(), testReader.getId()));
        verify(loanDao, never()).update(any());
    }

    @Test
    void testReturnBook_NoActiveLoan() {
        when(bookDao.findById(testBook.getId())).thenReturn(Optional.of(testBook));
        when(readerDao.findById(testReader.getId())).thenReturn(Optional.of(testReader));
        when(loanDao.findByReaderId(testReader.getId())).thenReturn(Collections.emptyList());

        assertThrows(InvalidLoanOperationException.class, () -> loanService.returnBook(testBook.getId(), testReader.getId()));
        verify(loanDao, never()).update(any());
    }

    @Test
    void testReturnBook_WrongBook() {
        UUID otherBookId = UUID.randomUUID();
        when(bookDao.findById(otherBookId)).thenReturn(Optional.of(testBook));
        when(readerDao.findById(testReader.getId())).thenReturn(Optional.of(testReader));
        when(loanDao.findByReaderId(testReader.getId())).thenReturn(List.of(testLoan));

        assertThrows(InvalidLoanOperationException.class, () -> loanService.returnBook(otherBookId, testReader.getId()));
        verify(loanDao, never()).update(any());
    }

    @Test
    void testGetLoansByReader_Success() {
        when(readerDao.findById(testReader.getId())).thenReturn(Optional.of(testReader));
        when(loanDao.findByReaderId(testReader.getId())).thenReturn(List.of(testLoan));

        List<Loan> result = loanService.getLoansByReader(testReader.getId());

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testLoan.getId(), result.get(0).getId());
        verify(readerDao).findById(testReader.getId());
        verify(loanDao).findByReaderId(testReader.getId());
    }

    @Test
    void testGetLoansByReader_NullReaderId() {
        assertThrows(ValidationException.class, () -> loanService.getLoansByReader(null));
        verify(loanDao, never()).findByReaderId(any());
    }

    @Test
    void testGetLoansByReader_ReaderNotFound() {
        when(readerDao.findById(testReader.getId())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> loanService.getLoansByReader(testReader.getId()));
        verify(loanDao, never()).findByReaderId(any());
    }

    @Test
    void testGetLoansByBook_Success() {
        when(bookDao.findById(testBook.getId())).thenReturn(Optional.of(testBook));
        when(loanDao.findByBookId(testBook.getId())).thenReturn(List.of(testLoan));

        List<Loan> result = loanService.getLoansByBook(testBook.getId());

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testLoan.getId(), result.get(0).getId());
        verify(bookDao).findById(testBook.getId());
        verify(loanDao).findByBookId(testBook.getId());
    }

    @Test
    void testGetLoansByBook_NullBookId() {
        assertThrows(ValidationException.class, () -> loanService.getLoansByBook(null));
        verify(loanDao, never()).findByBookId(any());
    }

    @Test
    void testGetLoansByBook_BookNotFound() {
        when(bookDao.findById(testBook.getId())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> loanService.getLoansByBook(testBook.getId()));
        verify(loanDao, never()).findByBookId(any());
    }

    @Test
    void testUpdateOverdueLoans_Success() {
        LocalDate overdueDate = LocalDate.of(2024, 1, 1);
        Loan overdueLoan = new Loan();
        overdueLoan.setId(UUID.randomUUID());
        overdueLoan.setBookId(testBook.getId());
        overdueLoan.setReaderId(testReader.getId());
        overdueLoan.setStatus(LoanStatus.ACTIVE);
        overdueLoan.setReturnDate(overdueDate);

        when(loanDao.findByReturnDate(overdueDate)).thenReturn(List.of(overdueLoan));

        int result = loanService.updateOverdueLoans(overdueDate);

        assertEquals(1, result);
        verify(loanDao).findByReturnDate(overdueDate);
        verify(loanDao).update(any(Loan.class));
        verify(eventPublisher).publishLoanOverdueEvent(any(BookEvent.class));
    }

    @Test
    void testUpdateOverdueLoans_NoOverdueLoans() {
        LocalDate overdueDate = LocalDate.of(2024, 1, 1);
        when(loanDao.findByReturnDate(overdueDate)).thenReturn(Collections.emptyList());

        int result = loanService.updateOverdueLoans(overdueDate);

        assertEquals(0, result);
        verify(loanDao).findByReturnDate(overdueDate);
        verify(loanDao, never()).update(any());
        verify(eventPublisher, never()).publishLoanOverdueEvent(any());
    }

    @Test
    void testUpdateOverdueLoans_SkipsAlreadyOverdueLoans() {
        LocalDate overdueDate = LocalDate.of(2024, 1, 1);
        Loan alreadyOverdueLoan = new Loan();
        alreadyOverdueLoan.setId(UUID.randomUUID());
        alreadyOverdueLoan.setStatus(LoanStatus.OVERDUE);
        alreadyOverdueLoan.setReturnDate(overdueDate);

        when(loanDao.findByReturnDate(overdueDate)).thenReturn(List.of(alreadyOverdueLoan));

        int result = loanService.updateOverdueLoans(overdueDate);

        assertEquals(0, result);
        verify(loanDao).findByReturnDate(overdueDate);
        verify(loanDao, never()).update(any());
        verify(eventPublisher, never()).publishLoanOverdueEvent(any());
    }

    @Test
    void testUpdateOverdueLoans_SkipsReturnedLoans() {
        LocalDate overdueDate = LocalDate.of(2024, 1, 1);
        Loan returnedLoan = new Loan();
        returnedLoan.setId(UUID.randomUUID());
        returnedLoan.setStatus(LoanStatus.RETURNED);
        returnedLoan.setReturnDate(overdueDate);

        when(loanDao.findByReturnDate(overdueDate)).thenReturn(List.of(returnedLoan));

        int result = loanService.updateOverdueLoans(overdueDate);

        assertEquals(0, result);
        verify(loanDao).findByReturnDate(overdueDate);
        verify(loanDao, never()).update(any());
        verify(eventPublisher, never()).publishLoanOverdueEvent(any());
    }

    @Test
    void testCreateLoan_WithoutEventPublisher() {
        loanService.setEventPublisher(null);
        when(bookDao.findById(testBook.getId())).thenReturn(Optional.of(testBook));
        when(readerDao.findById(testReader.getId())).thenReturn(Optional.of(testReader));

        Loan result = loanService.createLoan(testBook.getId(), testReader.getId());

        assertNotNull(result);
        verify(loanDao).save(any(Loan.class));
        verify(eventPublisher, never()).publishLoanEvent(any());
    }

    @Test
    void testReturnBook_WithoutEventPublisher() {
        loanService.setEventPublisher(null);
        when(bookDao.findById(testBook.getId())).thenReturn(Optional.of(testBook));
        when(readerDao.findById(testReader.getId())).thenReturn(Optional.of(testReader));
        when(loanDao.findByReaderId(testReader.getId())).thenReturn(List.of(testLoan));

        Loan result = loanService.returnBook(testBook.getId(), testReader.getId());

        assertNotNull(result);
        verify(loanDao).update(any(Loan.class));
        verify(eventPublisher, never()).publishReturnEvent(any());
    }

    @Test
    void testLoanDateAndReturnDateGeneration() {
        when(bookDao.findById(testBook.getId())).thenReturn(Optional.of(testBook));
        when(readerDao.findById(testReader.getId())).thenReturn(Optional.of(testReader));

        Loan result = loanService.createLoan(testBook.getId(), testReader.getId());

        assertNotNull(result.getLoanDate());
        assertNotNull(result.getReturnDate());
        assertEquals(LocalDate.now(), result.getLoanDate());
        assertTrue(result.getReturnDate().isAfter(result.getLoanDate()));
    }

    @Test
    void testEventPublisherConfiguration() {
        ILibraryEventPublisher newPublisher = eventPublisher;

        loanService.setEventPublisher(newPublisher);

        when(bookDao.findById(testBook.getId())).thenReturn(Optional.of(testBook));
        when(readerDao.findById(testReader.getId())).thenReturn(Optional.of(testReader));

        loanService.createLoan(testBook.getId(), testReader.getId());

        verify(eventPublisher).publishLoanEvent(any(BookEvent.class));
    }
}
