package ua.nix.laba.library.core.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.nix.laba.library.api.constants.LibraryConstants;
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
import ua.nix.laba.library.api.service.LoanService;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class LoanServiceImpl implements LoanService {
    private static final Logger LOGGER = LoggerFactory.getLogger(LoanServiceImpl.class);

    private final LoanDao loanDao;
    private final BookDao bookDao;
    private final ReaderDao readerDao;
    private ILibraryEventPublisher eventPublisher;

    public LoanServiceImpl(LoanDao loanDao, BookDao bookDao, ReaderDao readerDao) {
        this.loanDao = loanDao;
        this.bookDao = bookDao;
        this.readerDao = readerDao;
    }

    @Override
    public Loan createLoan(UUID bookId, UUID readerId) {
        LOGGER.debug("Creating loan for book: {} to reader: {}", bookId, readerId);

        validateLoanInput(bookId, readerId);

        Book book = bookDao.findById(bookId)
            .orElseThrow(() -> new EntityNotFoundException("Book with id: " + bookId + " not found"));

        if (!book.isAvailable()) {
            throw new BookNotAvailableException("Book with id: " + bookId + " is not available");
        }

        Reader reader = readerDao.findById(readerId)
            .orElseThrow(() -> new EntityNotFoundException("Reader with id: " + readerId + " not found"));

        Loan loan = createNewLoan(bookId, readerId);

        loanDao.save(loan);
        book.setAvailable(false);
        bookDao.update(book);

        publishLoanEvent(loan, book, reader);

        LOGGER.info("Successfully created loan: {} for book: {} to reader: {}",
            loan.getId(), bookId, readerId);
        return loan;
    }

    @Override
    public Loan returnBook(UUID bookId, UUID readerId) {
        LOGGER.debug("Processing book return for book: {} from reader: {}", bookId, readerId);

        validateLoanInput(bookId, readerId);

        Book book = bookDao.findById(bookId)
            .orElseThrow(() -> new EntityNotFoundException("Book with id: " + bookId + " not found"));

        Reader reader = readerDao.findById(readerId)
            .orElseThrow(() -> new EntityNotFoundException("Reader with id: " + readerId + " not found"));

        Loan activeLoan = findActiveLoan(bookId, readerId);

        activeLoan.setStatus(LoanStatus.RETURNED);
        activeLoan.setReturnDate(LocalDate.now());
        loanDao.update(activeLoan);
        book.setAvailable(true);
        bookDao.update(book);

        publishReturnEvent(activeLoan, book, reader);

        LOGGER.info("Successfully processed return for loan: {}", activeLoan.getId());
        return activeLoan;

    }

    @Override
    public List<Loan> getLoansByReader(UUID readerId) {
        LOGGER.debug("Getting loans for reader: {}", readerId);

        if (readerId == null) {
            throw new ValidationException("Reader ID cannot be null");
        }

        readerDao.findById(readerId)
            .orElseThrow(() -> new EntityNotFoundException("Reader with id: " + readerId + " not found"));

        List<Loan> loans = loanDao.findByReaderId(readerId);
        LOGGER.debug("Found {} loans for reader: {}", loans.size(), readerId);
        return loans;
    }

    @Override
    public List<Loan> getLoansByBook(UUID bookId) {
        LOGGER.debug("Getting loans for book: {}", bookId);

        if (bookId == null) {
            throw new ValidationException("Book ID cannot be null");
        }

        bookDao.findById(bookId)
            .orElseThrow(() -> new EntityNotFoundException("Book with id: " + bookId + " not found"));

        List<Loan> loans = loanDao.findByBookId(bookId);
        LOGGER.debug("Found {} loans for book: {}", loans.size(), bookId);
        return loans;
    }

    @Override
    public int updateOverdueLoans(LocalDate date) {
        LOGGER.info("Starting overdue loan check for date: {}", date);
        List<Loan> overdueLoans = loanDao.findByReturnDate(date)
            .stream()
            .filter(loan -> loan.getStatus() == LoanStatus.ACTIVE)
            .peek(loan -> {
                loan.setStatus(LoanStatus.OVERDUE);
                loanDao.update(loan);
                publishOverdueEvent(loan);
            })
            .collect(Collectors.toList());

        LOGGER.info("Finished overdue loan check. Updated {} loans.", overdueLoans.size());
        return overdueLoans.size();
    }

    private void validateLoanInput(UUID bookId, UUID readerId) {
        if (bookId == null) {
            throw new ValidationException("Book ID is required");
        }
        if (readerId == null) {
            throw new ValidationException("Reader ID is required");
        }
    }

    private Loan createNewLoan(UUID bookId, UUID readerId) {
        Loan loan = new Loan();
        loan.setId(UUID.randomUUID());
        loan.setBookId(bookId);
        loan.setReaderId(readerId);
        loan.setLoanDate(LocalDate.now());
        loan.setStatus(LoanStatus.ACTIVE);

        LocalDate expectedReturnDate = LocalDate.now().plusDays(LibraryConstants.DEFAULT_LOAN_PERIOD_DAYS);
        loan.setReturnDate(expectedReturnDate);

        return loan;
    }

    private Loan findActiveLoan(UUID bookId, UUID readerId) {
        List<Loan> readerLoans = loanDao.findByReaderId(readerId);
        return readerLoans.stream()
            .filter(loan -> loan.getBookId().equals(bookId) &&
                (loan.getStatus() == LoanStatus.ACTIVE) || (loan.getStatus() == LoanStatus.OVERDUE))
            .findFirst()
            .orElseThrow(() -> new InvalidLoanOperationException(
                String.format("No active loan found for book %s and reader %s",
                    bookId, readerId)));
    }

    private void publishLoanEvent(Loan loan, Book book, Reader reader) {
        if (eventPublisher != null) {
            BookEvent event = new BookEvent(
                LibraryConstants.EVENT_BOOK_LOANED,
                book.getId(),
                reader.getId(),
                loan.getId()
            );
            event.setBookTitle(book.getTitle());
            event.setReaderName(reader.getName());

            eventPublisher.publishLoanEvent(event);
            LOGGER.debug("Published loan event for loan: {}", loan.getId());
        }
    }

    private void publishReturnEvent(Loan loan, Book book, Reader reader) {
        if (eventPublisher != null) {
            BookEvent event = new BookEvent(
                LibraryConstants.EVENT_BOOK_RETURNED,
                book.getId(),
                reader.getId(),
                loan.getId()
            );
            event.setBookTitle(book.getTitle());
            event.setReaderName(reader.getName());

            eventPublisher.publishReturnEvent(event);
            LOGGER.debug("Published return event for loan: {}", loan.getId());
        }
    }

    private void publishOverdueEvent(Loan loan) {
        if (eventPublisher != null) {
            BookEvent event = new BookEvent(
                LibraryConstants.EVENT_LOAN_OVERDUE,
                loan.getBookId(),
                loan.getReaderId(),
                loan.getId()
            );

            eventPublisher.publishLoanOverdueEvent(event);
            LOGGER.debug("Published overdue event for loan: {}", loan.getId());
        }
    }

    public void setEventPublisher(ILibraryEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
        LOGGER.debug("JMS event publisher configured");
    }
}
