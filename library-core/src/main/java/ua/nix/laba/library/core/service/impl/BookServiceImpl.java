package ua.nix.laba.library.core.service.impl;

import java.util.List;
import java.util.UUID;
import ua.nix.laba.library.api.dao.BookDao;
import ua.nix.laba.library.api.dto.BookPageResponseDto;
import ua.nix.laba.library.api.entity.Book;
import ua.nix.laba.library.api.exception.EntityNotFoundException;
import ua.nix.laba.library.api.exception.InvalidRequest;
import ua.nix.laba.library.api.exception.ValidationException;
import ua.nix.laba.library.api.service.BookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BookServiceImpl implements BookService {
    private static final Logger LOGGER = LoggerFactory.getLogger(BookServiceImpl.class);

    private final BookDao bookDao;

    public BookServiceImpl(BookDao bookDao) {
        this.bookDao = bookDao;
    }

    @Override
    public Book createBook(Book book) {
        LOGGER.debug("Creating new book...");

        validateBook(book);
        setIdAndAvailableIfIdNull(book);

        bookDao.save(book);
        LOGGER.info("Successfully created book: {} with ID: {}", book.getTitle(), book.getId());
        return book;


    }

    @Override
    public Book updateBook(Book book) {
        LOGGER.debug("Updating book: {}", book.getId());

        validateBook(book);

        if (book.getId() == null) {
            throw new InvalidRequest("Book ID is required for update operation");
        }

        findBookById(book.getId());

        bookDao.update(book);
        LOGGER.info("Successfully updated book: {}", book.getId());
        return book;


    }

    @Override
    public void deleteBook(UUID bookId) {
        LOGGER.debug("Deleting book: {}", bookId);

        if (bookId == null) {
            throw new InvalidRequest("Book ID is required for delete operation");
        }

        Book book = findBookById(bookId);

        bookDao.delete(book);
        LOGGER.info("Successfully deleted book: {} ({})", book.getTitle(), bookId);
    }

    @Override
    public Book findBookById(UUID bookId) {
        LOGGER.debug("Finding book by ID: {}", bookId);

        if (bookId == null) {
            throw new InvalidRequest("Book ID cannot be null");
        }

        return bookDao.findById(bookId)
                .orElseThrow(() -> new EntityNotFoundException("Book with ID: " + bookId + " not found"));
    }

    @Override
    public List<Book> findBooksByAuthor(String author) {
        LOGGER.debug("Finding books by author: {}", author);

        if (author == null || author.trim().isEmpty()) {
            LOGGER.warn("Author parameter is null or empty");
            return List.of();
        }

        List<Book> books = bookDao.findByAuthor(author.trim());
        LOGGER.debug("Found {} books by author: {}", books.size(), author);
        return books;
    }

    @Override
    public List<Book> findBooksByTitle(String title) {
        LOGGER.debug("Finding books by title: {}", title);

        if (title == null || title.trim().isEmpty()) {
            LOGGER.warn("Title parameter is null or empty");
            return List.of();
        }

        List<Book> books = bookDao.findByTitle(title.trim());
        LOGGER.debug("Found {} books by title: {}", books.size(), title);
        return books;
    }

    @Override
    public List<Book> getAllBooks() {
        LOGGER.debug("Retrieving all books");

        List<Book> books = bookDao.findAll();
        LOGGER.debug("Found {} total books", books.size());
        return books;
    }

    @Override
    public BookPageResponseDto getAllBooksPaginated(String pageToken, int pageSize) {
        LOGGER.debug("Retrieving books paginated, pageToken: {}, pageSize: {}", pageToken, pageSize);

        if (pageSize <= 0) {
            pageSize = 10;
        }
        if (pageSize > 100) {
            pageSize = 100;
        }

        List<Book> books = bookDao.findAllPaginated(pageToken, pageSize + 1);

        boolean hasMore = books.size() > pageSize;
        String nextPageToken = null;

        if (hasMore) {
            books = books.subList(0, pageSize);
            nextPageToken = books.get(books.size() - 1).getId().toString();
        }

        BookPageResponseDto response = new BookPageResponseDto(books, nextPageToken, pageSize, hasMore);

        LOGGER.debug("Found {} books for page, hasMore: {}", books.size(), hasMore);
        return response;
    }

    private void setIdAndAvailableIfIdNull(Book book) {
        if (book.getId() == null) {
            book.setId(UUID.randomUUID());
            book.setAvailable(true);
        }
    }

    private void validateBook(Book book) {
        if (book == null) {
            throw new ValidationException("Book cannot be null");
        }

        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            throw new ValidationException("Book title is required");
        }

        if (book.getAuthor() == null || book.getAuthor().trim().isEmpty()) {
            throw new ValidationException("Book author is required");
        }

        if (book.getIsbn() == null || book.getIsbn().trim().isEmpty()) {
            throw new ValidationException("Book ISBN is required");
        }

        book.setTitle(book.getTitle().trim());
        book.setAuthor(book.getAuthor().trim());
        book.setIsbn(book.getIsbn().trim());

        if (!isValidIsbn(book.getIsbn())) {
            throw new ValidationException("Invalid ISBN format: " + book.getIsbn());
        }
    }

    private boolean isValidIsbn(String isbn) {
        if (isbn == null) return false;

        String cleanIsbn = isbn.replaceAll("[-\\s]", "");

        return cleanIsbn.matches("\\d{10}") || cleanIsbn.matches("\\d{13}");
    }
}
