package ua.nix.laba.library.core.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.nix.laba.library.api.dao.BookDao;
import ua.nix.laba.library.api.entity.Book;
import ua.nix.laba.library.api.exception.EntityNotFoundException;
import ua.nix.laba.library.api.exception.InvalidRequest;
import ua.nix.laba.library.api.exception.ValidationException;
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
class BookServiceImplTest {

    @Mock
    private BookDao bookDao;

    private BookServiceImpl bookService;
    private Book testBook;

    @BeforeEach
    void setUp() {
        bookService = new BookServiceImpl(bookDao);

        testBook = new Book();
        testBook.setId(UUID.randomUUID());
        testBook.setTitle("Test Book");
        testBook.setAuthor("Test Author");
        testBook.setIsbn("978-0123456789");
        testBook.setAvailable(true);

        lenient().doNothing().when(bookDao).save(any(Book.class));
        lenient().doNothing().when(bookDao).update(any(Book.class));
        lenient().doNothing().when(bookDao).delete(any(Book.class));
    }

    @Test
    void testCreateBook_Success() {
        Book newBook = new Book();
        newBook.setTitle("New Book");
        newBook.setAuthor("New Author");
        newBook.setIsbn("1234567890");

        Book result = bookService.createBook(newBook);

        assertNotNull(result);
        assertNotNull(result.getId());
        assertTrue(result.isAvailable());
        assertEquals("New Book", result.getTitle());
        assertEquals("New Author", result.getAuthor());
        assertEquals("1234567890", result.getIsbn());
        verify(bookDao).save(result);
    }

    @Test
    void testCreateBook_WithExistingId() {
        Book existingBook = new Book();
        existingBook.setId(UUID.randomUUID());
        existingBook.setTitle("Existing Book");
        existingBook.setAuthor("Existing Author");
        existingBook.setIsbn("1234567890");
        existingBook.setAvailable(false);

        Book result = bookService.createBook(existingBook);

        assertNotNull(result);
        assertEquals(existingBook.getId(), result.getId());
        assertFalse(result.isAvailable());
        verify(bookDao).save(result);
    }

    @Test
    void testCreateBook_NullBook() {
        assertThrows(ValidationException.class, () -> bookService.createBook(null));
        verify(bookDao, never()).save(any());
    }

    @Test
    void testCreateBook_EmptyTitle() {
        Book book = new Book();
        book.setTitle("");
        book.setAuthor("Author");
        book.setIsbn("1234567890");

        assertThrows(ValidationException.class, () -> bookService.createBook(book));
        verify(bookDao, never()).save(any());
    }

    @Test
    void testCreateBook_NullAuthor() {
        Book book = new Book();
        book.setTitle("Title");
        book.setAuthor(null);
        book.setIsbn("1234567890");

        assertThrows(ValidationException.class, () -> bookService.createBook(book));
        verify(bookDao, never()).save(any());
    }

    @Test
    void testCreateBook_InvalidIsbn() {
        Book book = new Book();
        book.setTitle("Title");
        book.setAuthor("Author");
        book.setIsbn("invalid-isbn");

        assertThrows(ValidationException.class, () -> bookService.createBook(book));
        verify(bookDao, never()).save(any());
    }

    @Test
    void testCreateBook_ValidIsbn10() {
        Book book = new Book();
        book.setTitle("Title");
        book.setAuthor("Author");
        book.setIsbn("1234567890");

        Book result = bookService.createBook(book);

        assertNotNull(result);
        assertEquals("1234567890", result.getIsbn());
        verify(bookDao).save(result);
    }

    @Test
    void testCreateBook_ValidIsbn13() {
        Book book = new Book();
        book.setTitle("Title");
        book.setAuthor("Author");
        book.setIsbn("9781234567890");

        Book result = bookService.createBook(book);

        assertNotNull(result);
        assertEquals("9781234567890", result.getIsbn());
        verify(bookDao).save(result);
    }

    @Test
    void testCreateBook_IsbnWithDashes() {
        Book book = new Book();
        book.setTitle("Title");
        book.setAuthor("Author");
        book.setIsbn("978-1-234-56789-0");

        Book result = bookService.createBook(book);

        assertNotNull(result);
        assertEquals("978-1-234-56789-0", result.getIsbn());
        verify(bookDao).save(result);
    }

    @Test
    void testUpdateBook_Success() {
        when(bookDao.findById(testBook.getId())).thenReturn(Optional.of(testBook));

        Book result = bookService.updateBook(testBook);

        assertNotNull(result);
        assertEquals(testBook.getId(), result.getId());
        verify(bookDao).findById(testBook.getId());
        verify(bookDao).update(testBook);
    }

    @Test
    void testUpdateBook_NullId() {
        Book book = new Book();
        book.setTitle("Title");
        book.setAuthor("Author");
        book.setIsbn("1234567890");

        assertThrows(InvalidRequest.class, () -> bookService.updateBook(book));
        verify(bookDao, never()).update(any());
    }

    @Test
    void testUpdateBook_BookNotFound() {
        when(bookDao.findById(testBook.getId())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> bookService.updateBook(testBook));
        verify(bookDao, never()).update(any());
    }

    @Test
    void testDeleteBook_Success() {
        UUID bookId = testBook.getId();
        when(bookDao.findById(bookId)).thenReturn(Optional.of(testBook));

        bookService.deleteBook(bookId);

        verify(bookDao).findById(bookId);
        verify(bookDao).delete(testBook);
    }

    @Test
    void testDeleteBook_NullId() {
        assertThrows(InvalidRequest.class, () -> bookService.deleteBook(null));
        verify(bookDao, never()).delete(any());
    }

    @Test
    void testDeleteBook_BookNotFound() {
        UUID bookId = UUID.randomUUID();
        when(bookDao.findById(bookId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> bookService.deleteBook(bookId));
        verify(bookDao, never()).delete(any());
    }

    @Test
    void testFindBookById_Success() {
        UUID bookId = testBook.getId();
        when(bookDao.findById(bookId)).thenReturn(Optional.of(testBook));

        Book result = bookService.findBookById(bookId);

        assertNotNull(result);
        assertEquals(testBook.getId(), result.getId());
        verify(bookDao).findById(bookId);
    }

    @Test
    void testFindBookById_NullId() {
        assertThrows(InvalidRequest.class, () -> bookService.findBookById(null));
    }

    @Test
    void testFindBookById_NotFound() {
        UUID bookId = UUID.randomUUID();
        when(bookDao.findById(bookId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> bookService.findBookById(bookId));
    }

    @Test
    void testFindBooksByAuthor_Success() {
        String author = "Test Author";
        when(bookDao.findByAuthor(author)).thenReturn(List.of(testBook));

        List<Book> result = bookService.findBooksByAuthor(author);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testBook.getId(), result.get(0).getId());
        verify(bookDao).findByAuthor(author);
    }

    @Test
    void testFindBooksByAuthor_EmptyAuthor() {
        List<Book> result = bookService.findBooksByAuthor("");

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(bookDao, never()).findByAuthor(any());
    }

    @Test
    void testFindBooksByAuthor_NullAuthor() {
        List<Book> result = bookService.findBooksByAuthor(null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(bookDao, never()).findByAuthor(any());
    }

    @Test
    void testFindBooksByTitle_Success() {
        String title = "Test Book";
        when(bookDao.findByTitle(title)).thenReturn(List.of(testBook));

        List<Book> result = bookService.findBooksByTitle(title);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testBook.getId(), result.get(0).getId());
        verify(bookDao).findByTitle(title);
    }

    @Test
    void testFindBooksByTitle_EmptyTitle() {
        List<Book> result = bookService.findBooksByTitle("");

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(bookDao, never()).findByTitle(any());
    }

    @Test
    void testGetAllBooks_Success() {
        when(bookDao.findAll()).thenReturn(List.of(testBook));

        List<Book> result = bookService.getAllBooks();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testBook.getId(), result.get(0).getId());
        verify(bookDao).findAll();
    }

    @Test
    void testGetAllBooks_EmptyResult() {
        when(bookDao.findAll()).thenReturn(Collections.emptyList());

        List<Book> result = bookService.getAllBooks();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(bookDao).findAll();
    }

    @Test
    void testCreateBook_TrimWhitespace() {
        Book book = new Book();
        book.setTitle("  Title with spaces  ");
        book.setAuthor("  Author with spaces  ");
        book.setIsbn("  1234567890  ");

        Book result = bookService.createBook(book);

        assertEquals("Title with spaces", result.getTitle());
        assertEquals("Author with spaces", result.getAuthor());
        assertEquals("1234567890", result.getIsbn());
        verify(bookDao).save(result);
    }
}
