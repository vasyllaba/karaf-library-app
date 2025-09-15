package ua.nix.laba.library.api.service;

import ua.nix.laba.library.api.dto.BookPageResponseDto;
import ua.nix.laba.library.api.entity.Book;
import java.util.List;
import java.util.UUID;

public interface BookService {
    Book createBook(Book book);
    Book updateBook(Book book);
    void deleteBook(UUID bookId);
    Book findBookById(UUID bookId);
    List<Book> findBooksByAuthor(String author);
    List<Book> findBooksByTitle(String title);
    List<Book> getAllBooks();
    BookPageResponseDto getAllBooksPaginated(String pageToken, int pageSize);
}
