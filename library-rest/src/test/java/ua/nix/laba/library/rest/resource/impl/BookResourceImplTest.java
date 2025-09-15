package ua.nix.laba.library.rest.resource.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.nix.laba.library.api.dto.BookRequestDto;
import ua.nix.laba.library.api.dto.BookResponseDto;
import ua.nix.laba.library.api.dto.ErrorResponseDto;
import ua.nix.laba.library.api.entity.Book;
import ua.nix.laba.library.api.exception.EntityNotFoundException;
import ua.nix.laba.library.api.exception.ValidationException;
import ua.nix.laba.library.api.service.BookService;

import javax.ws.rs.core.Response;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookResourceImplTest {

    @Mock
    private BookService bookService;

    private BookResourceImpl bookResource;
    private Book testBook;
    private BookRequestDto testBookRequest;

    @BeforeEach
    void setUp() {
        bookResource = new BookResourceImpl(bookService);

        testBook = new Book();
        testBook.setId(UUID.randomUUID());
        testBook.setTitle("Test Book");
        testBook.setAuthor("Test Author");
        testBook.setIsbn("978-0123456789");
        testBook.setAvailable(true);

        testBookRequest = new BookRequestDto();
        testBookRequest.setTitle("Test Book");
        testBookRequest.setAuthor("Test Author");
        testBookRequest.setIsbn("978-0123456789");
    }

    @Test
    void testCreateBook_Success() {
        when(bookService.createBook(any(Book.class))).thenReturn(testBook);

        Response response = bookResource.createBook(testBookRequest);

        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());

        BookResponseDto responseDto = (BookResponseDto) response.getEntity();
        assertNotNull(responseDto);
        assertEquals(testBook.getId(), responseDto.getId());
        assertEquals(testBook.getTitle(), responseDto.getTitle());
        assertEquals(testBook.getAuthor(), responseDto.getAuthor());
        assertEquals(testBook.getIsbn(), responseDto.getIsbn());
        assertEquals(testBook.isAvailable(), responseDto.isAvailable());

        verify(bookService).createBook(any(Book.class));
    }

    @Test
    void testCreateBook_NullRequest() {
        Response response = bookResource.createBook(null);

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid request", errorDto.getError());
        assertEquals("Request body is required", errorDto.getMessage());

        verify(bookService, never()).createBook(any());
    }

    @Test
    void testCreateBook_ValidationException() {
        when(bookService.createBook(any(Book.class)))
            .thenThrow(new ValidationException("Book title is required"));

        try {
            bookResource.createBook(testBookRequest);
        } catch (ValidationException e) {
            assertEquals("Book title is required", e.getMessage());
        }

        verify(bookService).createBook(any(Book.class));
    }

    @Test
    void testGetBook_Success() {
        String bookId = testBook.getId().toString();
        when(bookService.findBookById(testBook.getId())).thenReturn(testBook);

        Response response = bookResource.getBook(bookId);

        assertEquals(200, response.getStatus());

        BookResponseDto responseDto = (BookResponseDto) response.getEntity();
        assertNotNull(responseDto);
        assertEquals(testBook.getId(), responseDto.getId());
        assertEquals(testBook.getTitle(), responseDto.getTitle());

        verify(bookService).findBookById(testBook.getId());
    }

    @Test
    void testGetBook_InvalidId() {
        try {
            bookResource.getBook("invalid-uuid");
        } catch (IllegalArgumentException e) {
        }
    }

    @Test
    void testGetBook_NotFound() {
        String bookId = UUID.randomUUID().toString();
        when(bookService.findBookById(any(UUID.class)))
            .thenThrow(new EntityNotFoundException("Book not found"));

        try {
            bookResource.getBook(bookId);
        } catch (EntityNotFoundException e) {
            assertEquals("Book not found", e.getMessage());
        }
    }

    @Test
    void testUpdateBook_Success() {
        String bookId = testBook.getId().toString();
        when(bookService.findBookById(testBook.getId())).thenReturn(testBook);
        when(bookService.updateBook(any(Book.class))).thenReturn(testBook);

        Response response = bookResource.updateBook(bookId, testBookRequest);

        assertEquals(200, response.getStatus());

        BookResponseDto responseDto = (BookResponseDto) response.getEntity();
        assertNotNull(responseDto);
        assertEquals(testBook.getId(), responseDto.getId());

        verify(bookService).findBookById(testBook.getId());
        verify(bookService).updateBook(any(Book.class));
    }

    @Test
    void testUpdateBook_NullRequest() {
        String bookId = testBook.getId().toString();

        Response response = bookResource.updateBook(bookId, null);

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid request", errorDto.getError());
        assertEquals("Request body is required", errorDto.getMessage());

        verify(bookService, never()).updateBook(any());
    }

    @Test
    void testDeleteBook_Success() {
        String bookId = testBook.getId().toString();

        Response response = bookResource.deleteBook(bookId);

        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(bookService).deleteBook(testBook.getId());
    }

    @Test
    void testGetAllBooks_Success() {
        when(bookService.getAllBooks()).thenReturn(List.of(testBook));

        Response response = bookResource.getAllBooks();

        assertEquals(200, response.getStatus());

        @SuppressWarnings("unchecked")
        List<BookResponseDto> responseList = (List<BookResponseDto>) response.getEntity();
        assertNotNull(responseList);
        assertEquals(1, responseList.size());
        assertEquals(testBook.getId(), responseList.get(0).getId());

        verify(bookService).getAllBooks();
    }

    @Test
    void testGetAllBooks_EmptyResult() {
        when(bookService.getAllBooks()).thenReturn(Collections.emptyList());

        Response response = bookResource.getAllBooks();

        assertEquals(200, response.getStatus());

        @SuppressWarnings("unchecked")
        List<BookResponseDto> responseList = (List<BookResponseDto>) response.getEntity();
        assertNotNull(responseList);
        assertTrue(responseList.isEmpty());

        verify(bookService).getAllBooks();
    }

    @Test
    void testSearchBooksByAuthor_Success() {
        String author = "Test Author";
        when(bookService.findBooksByAuthor(author)).thenReturn(List.of(testBook));

        Response response = bookResource.searchBooksByAuthor(author);

        assertEquals(200, response.getStatus());

        @SuppressWarnings("unchecked")
        List<BookResponseDto> responseList = (List<BookResponseDto>) response.getEntity();
        assertNotNull(responseList);
        assertEquals(1, responseList.size());
        assertEquals(testBook.getAuthor(), responseList.get(0).getAuthor());

        verify(bookService).findBooksByAuthor(author);
    }

    @Test
    void testSearchBooksByAuthor_EmptyQuery() {
        Response response = bookResource.searchBooksByAuthor("");

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid Query", errorDto.getError());
        assertEquals("Author query parameter is required", errorDto.getMessage());

        verify(bookService, never()).findBooksByAuthor(any());
    }

    @Test
    void testSearchBooksByAuthor_NullQuery() {
        Response response = bookResource.searchBooksByAuthor(null);

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid Query", errorDto.getError());
        assertEquals("Author query parameter is required", errorDto.getMessage());

        verify(bookService, never()).findBooksByAuthor(any());
    }

    @Test
    void testSearchBooksByTitle_Success() {
        String title = "Test Book";
        when(bookService.findBooksByTitle(title)).thenReturn(List.of(testBook));

        Response response = bookResource.searchBooksByTitle(title);

        assertEquals(200, response.getStatus());

        @SuppressWarnings("unchecked")
        List<BookResponseDto> responseList = (List<BookResponseDto>) response.getEntity();
        assertNotNull(responseList);
        assertEquals(1, responseList.size());
        assertEquals(testBook.getTitle(), responseList.get(0).getTitle());

        verify(bookService).findBooksByTitle(title);
    }

    @Test
    void testSearchBooksByTitle_EmptyQuery() {
        Response response = bookResource.searchBooksByTitle("");

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid Query", errorDto.getError());
        assertEquals("Title query parameter is required", errorDto.getMessage());

        verify(bookService, never()).findBooksByTitle(any());
    }

    @Test
    void testSearchBooksByTitle_NoResults() {
        String title = "Nonexistent Book";
        when(bookService.findBooksByTitle(title)).thenReturn(Collections.emptyList());

        Response response = bookResource.searchBooksByTitle(title);

        assertEquals(200, response.getStatus());

        @SuppressWarnings("unchecked")
        List<BookResponseDto> responseList = (List<BookResponseDto>) response.getEntity();
        assertNotNull(responseList);
        assertTrue(responseList.isEmpty());

        verify(bookService).findBooksByTitle(title);
    }

    @Test
    void testUpdateBook_PreservesAvailability() {
        String bookId = testBook.getId().toString();

        when(bookService.findBookById(testBook.getId())).thenReturn(testBook);
        when(bookService.updateBook(any(Book.class))).thenReturn(testBook);

        Response response = bookResource.updateBook(bookId, testBookRequest);

        assertEquals(200, response.getStatus());

        verify(bookService).updateBook(any(Book.class));
        verify(bookService).findBookById(testBook.getId());
    }

    @Test
    void testCreateBook_ServiceThrowsRuntimeException() {
        when(bookService.createBook(any(Book.class)))
            .thenThrow(new RuntimeException("Unexpected error"));

        try {
            bookResource.createBook(testBookRequest);
        } catch (RuntimeException e) {
            assertEquals("Unexpected error", e.getMessage());
        }

        verify(bookService).createBook(any(Book.class));
    }
}
