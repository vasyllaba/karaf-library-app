package ua.nix.laba.library.api.dao;

import ua.nix.laba.library.api.entity.Book;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookDao {
    void save(Book book);
    Optional<Book> findById(UUID id);
    List<Book> findByAuthor(String author);
    List<Book> findByTitle(String title);
    List<Book> findAll();
    void update(Book book);
    void delete(Book book);
    List<Book> findAllPaginated(String lastSeenId, int pageSize);
}
