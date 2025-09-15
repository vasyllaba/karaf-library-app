package ua.nix.laba.library.persistence.dao.impl;

import com.datastax.driver.core.BatchStatement;
import com.datastax.driver.core.BoundStatement;
import com.datastax.driver.core.ColumnDefinitions;
import com.datastax.driver.core.PreparedStatement;
import com.datastax.driver.core.ResultSet;
import com.datastax.driver.core.Row;
import com.datastax.driver.core.Session;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.nix.laba.library.api.entity.Book;
import ua.nix.laba.library.api.exception.PersistenceException;
import ua.nix.laba.library.persistence.config.CassandraConfig;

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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookDaoImplTest {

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

    @Mock
    private ColumnDefinitions columnDefinitions;

    private BookDaoImpl bookDao;
    private Book testBook;

    @BeforeEach
    void setUp() {
        bookDao = new BookDaoImpl();
        bookDao.setCassandraConfig(cassandraConfig);

        testBook = new Book();
        testBook.setId(UUID.randomUUID());
        testBook.setTitle("Test Book");
        testBook.setAuthor("Test Author");
        testBook.setIsbn("978-0123456789");
        testBook.setAvailable(true);

        when(cassandraConfig.getSession()).thenReturn(session);
        when(session.prepare(anyString())).thenReturn(preparedStatement);
        lenient().when(preparedStatement.bind(any())).thenReturn(boundStatement);
        lenient().when(preparedStatement.bind(any(), any())).thenReturn(boundStatement);
        lenient().when(preparedStatement.bind(any(), any(), any())).thenReturn(boundStatement);
        lenient().when(preparedStatement.bind(any(), any(), any(), any(), any())).thenReturn(boundStatement);
        lenient().when(preparedStatement.bind()).thenReturn(boundStatement);

        lenient().when(session.execute(any(BatchStatement.class))).thenReturn(resultSet);
        lenient().when(session.execute(any(BoundStatement.class))).thenReturn(resultSet);
        lenient().when(resultSet.wasApplied()).thenReturn(true);

        bookDao.init();
    }

    @Test
    void testInit() {
        verify(session, times(15)).prepare(anyString());
    }

    @Test
    void testSave_Success() {
        bookDao.save(testBook);

        verify(session).execute(any(BatchStatement.class));
    }

    @Test
    void testFindById_Found() {
        UUID bookId = testBook.getId();
        setupRowMock();
        when(resultSet.one()).thenReturn(row);

        Optional<Book> result = bookDao.findById(bookId);

        assertTrue(result.isPresent());
        Book foundBook = result.get();
        assertEquals(testBook.getId(), foundBook.getId());
        assertEquals(testBook.getTitle(), foundBook.getTitle());
        assertEquals(testBook.getAuthor(), foundBook.getAuthor());
        assertEquals(testBook.getIsbn(), foundBook.getIsbn());
        assertEquals(testBook.isAvailable(), foundBook.isAvailable());

        verify(session).execute(any(BoundStatement.class));
    }

    @Test
    void testFindById_NotFound() {
        UUID bookId = UUID.randomUUID();
        when(resultSet.one()).thenReturn(null);

        Optional<Book> result = bookDao.findById(bookId);

        assertFalse(result.isPresent());
        verify(session).execute(any(BoundStatement.class));
    }

    @Test
    void testFindByAuthor() {
        String author = testBook.getAuthor();
        setupRowMock();
        when(resultSet.all()).thenReturn(List.of(row));

        List<Book> result = bookDao.findByAuthor(author);

        assertNotNull(result);
        assertEquals(1, result.size());
        Book foundBook = result.get(0);
        assertEquals(testBook.getId(), foundBook.getId());
        assertEquals(testBook.getAuthor(), foundBook.getAuthor());

        verify(session).execute(any(BoundStatement.class));
    }

    @Test
    void testFindByTitle() {
        String title = testBook.getTitle();
        setupRowMock();
        when(resultSet.all()).thenReturn(List.of(row));

        List<Book> result = bookDao.findByTitle(title);

        assertNotNull(result);
        assertEquals(1, result.size());
        Book foundBook = result.get(0);
        assertEquals(testBook.getId(), foundBook.getId());
        assertEquals(testBook.getTitle(), foundBook.getTitle());

        verify(session).execute(any(BoundStatement.class));
    }

    @Test
    void testFindAll() {
        setupRowMock();
        when(resultSet.all()).thenReturn(List.of(row));

        List<Book> result = bookDao.findAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        Book foundBook = result.get(0);
        assertEquals(testBook.getId(), foundBook.getId());

        verify(session).execute(any(BoundStatement.class));
    }

    @Test
    void testUpdate_Success() {
        bookDao.update(testBook);

        verify(session).execute(any(BatchStatement.class));
    }

    @Test
    void testDelete_Success() {
        bookDao.delete(testBook);

        verify(session).execute(any(BatchStatement.class));
    }

    @Test
    void testSave_BatchFailure() {
        when(resultSet.wasApplied()).thenReturn(false);

        assertThrows(PersistenceException.class, () -> bookDao.save(testBook));
    }

    @Test
    void testUpdate_BatchFailure() {
        when(resultSet.wasApplied()).thenReturn(false);

        assertThrows(PersistenceException.class, () -> bookDao.update(testBook));
    }

    @Test
    void testDelete_BatchFailure() {
        when(resultSet.wasApplied()).thenReturn(false);

        assertThrows(PersistenceException.class, () -> bookDao.delete(testBook));
    }

    @Test
    void testFindByAuthor_EmptyResult() {
        String author = "Non-existent Author";
        when(resultSet.all()).thenReturn(Collections.emptyList());

        List<Book> result = bookDao.findByAuthor(author);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(session).execute(any(BoundStatement.class));
    }

    @Test
    void testFindByTitle_EmptyResult() {
        String title = "Non-existent Title";
        when(resultSet.all()).thenReturn(Collections.emptyList());

        List<Book> result = bookDao.findByTitle(title);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(session).execute(any(BoundStatement.class));
    }

    private void setupRowMock() {
        when(row.getColumnDefinitions()).thenReturn(columnDefinitions);
        when(columnDefinitions.contains("id")).thenReturn(true);
        lenient().when(columnDefinitions.contains("book_id")).thenReturn(false);
        when(row.getUUID("id")).thenReturn(testBook.getId());
        when(row.getString("title")).thenReturn(testBook.getTitle());
        when(row.getString("author")).thenReturn(testBook.getAuthor());
        when(row.getString("isbn")).thenReturn(testBook.getIsbn());
        when(row.getBool("available")).thenReturn(testBook.isAvailable());
    }
}
