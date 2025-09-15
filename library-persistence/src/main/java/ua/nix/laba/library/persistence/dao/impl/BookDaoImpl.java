package ua.nix.laba.library.persistence.dao.impl;

import com.datastax.driver.core.BatchStatement;
import com.datastax.driver.core.BoundStatement;
import com.datastax.driver.core.PreparedStatement;
import com.datastax.driver.core.ResultSet;
import com.datastax.driver.core.Row;
import com.datastax.driver.core.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.nix.laba.library.api.dao.BookDao;
import ua.nix.laba.library.api.entity.Book;
import ua.nix.laba.library.persistence.config.CassandraConfig;
import ua.nix.laba.library.persistence.util.CassandraUtil;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static ua.nix.laba.library.persistence.util.CassandraUtil.isSuccessOrThrow;

public class BookDaoImpl implements BookDao {
    private static final Logger LOGGER = LoggerFactory.getLogger(BookDaoImpl.class);

    private CassandraConfig cassandraConfig;

    private PreparedStatement insertBookById;
    private PreparedStatement insertBookByAuthor;
    private PreparedStatement insertBookByTitle;
    private PreparedStatement updateBookById;
    private PreparedStatement updateBookByAuthor;
    private PreparedStatement updateBookByTitle;
    private PreparedStatement selectBookById;
    private PreparedStatement selectBooksByAuthor;
    private PreparedStatement selectBooksByTitle;
    private PreparedStatement selectAllBooks;
    private PreparedStatement deleteBookById;
    private PreparedStatement deleteBookByAuthor;
    private PreparedStatement deleteBookByTitle;
    private PreparedStatement selectBooksPaginated;
    private PreparedStatement selectBooksLimit;

    public void init() {
        Session session = cassandraConfig.getSession();

        insertBookById = session.prepare(
            "INSERT INTO books_by_id (id, title, author, isbn, available) VALUES (?, ?, ?, ?, ?)");
        insertBookByAuthor = session.prepare(
            "INSERT INTO books_by_author (author, book_id, title, isbn, available) VALUES (?, ?, ?, ?, ?)");
        insertBookByTitle = session.prepare(
            "INSERT INTO books_by_title (title, book_id, author, isbn, available) VALUES (?, ?, ?, ?, ?)");

        updateBookById = session.prepare(
            "UPDATE books_by_id SET available = ? WHERE id = ?");
        updateBookByAuthor = session.prepare(
            "UPDATE books_by_author SET available = ? WHERE author = ? AND book_id = ?");
        updateBookByTitle = session.prepare(
            "UPDATE books_by_title SET available = ? WHERE title = ? AND book_id = ?");

        selectBookById = session.prepare("SELECT * FROM books_by_id WHERE id = ?");
        selectBooksByAuthor = session.prepare("SELECT * FROM books_by_author WHERE author = ?");
        selectBooksByTitle = session.prepare("SELECT * FROM books_by_title WHERE title = ?");
        selectAllBooks = session.prepare("SELECT * FROM books_by_id");
        selectBooksPaginated = session.prepare("SELECT * FROM books_by_id WHERE token(id) > token(?) LIMIT ?");
        selectBooksLimit = session.prepare("SELECT * FROM books_by_id LIMIT ?");

        deleteBookById = session.prepare("DELETE FROM books_by_id WHERE id = ?");
        deleteBookByAuthor = session.prepare("DELETE FROM books_by_author WHERE author = ? AND book_id = ?");
        deleteBookByTitle = session.prepare("DELETE FROM books_by_title WHERE title = ? AND book_id = ?");

        LOGGER.info("BookDaoImpl initialized with prepared statements");
    }

    @Override
    public void save(Book book) {
        BoundStatement insertBookByIdBoundStatement = insertBookById.bind(
            book.getId(), book.getTitle(), book.getAuthor(), book.getIsbn(), book.isAvailable());
        BoundStatement insertBookByAuthorBoundStatement = insertBookByAuthor.bind(
            book.getAuthor(), book.getId(), book.getTitle(), book.getIsbn(), book.isAvailable());
        BoundStatement insertBookByTitleBoundStatement = insertBookByTitle.bind(
            book.getTitle(), book.getId(), book.getAuthor(), book.getIsbn(), book.isAvailable());

        BatchStatement batch = new BatchStatement(BatchStatement.Type.UNLOGGED)
            .add(insertBookByIdBoundStatement)
            .add(insertBookByAuthorBoundStatement)
            .add(insertBookByTitleBoundStatement);

        isSuccessOrThrow(cassandraConfig.getSession().execute(batch));
        LOGGER.debug("Book saved with id: {}", book.getId());
    }

    @Override
    public Optional<Book> findById(UUID id) {
        LOGGER.debug("Finding book by id: {}", id);
        Row result = cassandraConfig.getSession()
            .execute(selectBookById.bind(id))
            .one();

        return Optional.ofNullable(
            CassandraUtil.mapRowToBook(result));
    }

    @Override
    public List<Book> findByAuthor(String author) {
        LOGGER.debug("Finding books by author: {}", author);

        ResultSet result = cassandraConfig.getSession()
            .execute(selectBooksByAuthor.bind(author));

        return result.all()
            .stream()
            .map(CassandraUtil::mapRowToBook)
            .collect(Collectors.toList());
    }

    @Override
    public List<Book> findByTitle(String title) {
        LOGGER.debug("Finding books by title: {}", title);

        ResultSet result = cassandraConfig.getSession()
            .execute(selectBooksByTitle.bind(title));

        return result.all()
            .stream()
            .map(CassandraUtil::mapRowToBook)
            .collect(Collectors.toList());
    }

    @Override
    public List<Book> findAll() {
        LOGGER.debug("Finding all books");

        ResultSet result = cassandraConfig.getSession()
            .execute(selectAllBooks.bind());

        return result.all()
            .stream()
            .map(CassandraUtil::mapRowToBook)
            .collect(Collectors.toList());
    }

    @Override
    public List<Book> findAllPaginated(String lastSeenId, int pageSize) {
        LOGGER.debug("Finding books paginated, lastSeenId: {}, pageSize: {}", lastSeenId, pageSize);

        BoundStatement boundStatement;
        if (lastSeenId == null || lastSeenId.trim().isEmpty()) {
            boundStatement = selectBooksLimit.bind(pageSize);
        } else {
            boundStatement = selectBooksPaginated.bind(UUID.fromString(lastSeenId), pageSize);
        }

        ResultSet result = cassandraConfig.getSession().execute(boundStatement);

        return result.all()
            .stream()
            .map(CassandraUtil::mapRowToBook)
            .collect(Collectors.toList());
    }

    @Override
    public void update(Book book) {
        BoundStatement updateBookByIdBoundStatement = updateBookById.bind(
            book.isAvailable(), book.getId());
        BoundStatement updateBookByAuthorBoundStatement = updateBookByAuthor.bind(
            book.isAvailable(), book.getAuthor(), book.getId());
        BoundStatement updateBookByTitleBoundStatement = updateBookByTitle.bind(
            book.isAvailable(), book.getTitle(), book.getId());

        BatchStatement batch = new BatchStatement(BatchStatement.Type.UNLOGGED)
            .add(updateBookByIdBoundStatement)
            .add(updateBookByAuthorBoundStatement)
            .add(updateBookByTitleBoundStatement);

        isSuccessOrThrow(cassandraConfig.getSession().execute(batch));

        LOGGER.debug("Updated book: {}", book.getId());
    }

    @Override
    public void delete(Book book) {
        LOGGER.debug("Deleting book: {}", book.getId());

        BatchStatement batch = new BatchStatement(BatchStatement.Type.UNLOGGED)
            .add(deleteBookById.bind(book.getId()))
            .add(deleteBookByAuthor.bind(book.getAuthor(), book.getId()))
            .add(deleteBookByTitle.bind(book.getTitle(), book.getId()));

        isSuccessOrThrow(cassandraConfig.getSession().execute(batch));
        LOGGER.debug("Book deleted: {}", book.getId());
    }

    public void setCassandraConfig(CassandraConfig cassandraConfig) {
        this.cassandraConfig = cassandraConfig;
    }
}
