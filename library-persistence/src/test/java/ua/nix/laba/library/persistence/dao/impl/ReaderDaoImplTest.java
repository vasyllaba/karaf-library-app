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
import ua.nix.laba.library.api.entity.Reader;
import ua.nix.laba.library.api.exception.PersistenceException;
import ua.nix.laba.library.persistence.config.CassandraConfig;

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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReaderDaoImplTest {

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

    private ReaderDaoImpl readerDao;
    private Reader testReader;

    @BeforeEach
    void setUp() {
        readerDao = new ReaderDaoImpl();
        readerDao.setCassandraConfig(cassandraConfig);

        testReader = new Reader();
        testReader.setId(UUID.randomUUID());
        testReader.setName("Test Reader");
        testReader.setEmail("test@example.com");
        testReader.setRegistrationDate(LocalDate.of(2024, 1, 15));

        when(cassandraConfig.getSession()).thenReturn(session);
        when(session.prepare(anyString())).thenReturn(preparedStatement);
        lenient().when(preparedStatement.bind(any())).thenReturn(boundStatement);
        lenient().when(preparedStatement.bind(any(), any())).thenReturn(boundStatement);
        lenient().when(preparedStatement.bind(any(), any(), any())).thenReturn(boundStatement);
        lenient().when(preparedStatement.bind(any(), any(), any(), any())).thenReturn(boundStatement);
        lenient().when(preparedStatement.bind()).thenReturn(boundStatement);

        lenient().when(session.execute(any(BatchStatement.class))).thenReturn(resultSet);
        lenient().when(session.execute(any(BoundStatement.class))).thenReturn(resultSet);
        lenient().when(resultSet.wasApplied()).thenReturn(true);

        readerDao.init();
    }

    @Test
    void testInit() {
        verify(session, times(9)).prepare(anyString());
    }

    @Test
    void testSave_Success() {
        readerDao.save(testReader);

        verify(session).execute(any(BatchStatement.class));
    }

    @Test
    void testFindById_Found() {
        UUID readerId = testReader.getId();
        setupRowMock();
        when(resultSet.one()).thenReturn(row);

        Optional<Reader> result = readerDao.findById(readerId);

        assertTrue(result.isPresent());
        Reader foundReader = result.get();
        assertEquals(testReader.getId(), foundReader.getId());
        assertEquals(testReader.getName(), foundReader.getName());
        assertEquals(testReader.getEmail(), foundReader.getEmail());
        assertEquals(testReader.getRegistrationDate(), foundReader.getRegistrationDate());

        verify(session).execute(any(BoundStatement.class));
    }

    @Test
    void testFindById_NotFound() {
        UUID readerId = UUID.randomUUID();
        when(resultSet.one()).thenReturn(null);

        Optional<Reader> result = readerDao.findById(readerId);

        assertFalse(result.isPresent());
        verify(session).execute(any(BoundStatement.class));
    }

    @Test
    void testFindByEmail_Found() {
        String email = testReader.getEmail();
        setupRowMock();
        when(resultSet.one()).thenReturn(row);

        Optional<Reader> result = readerDao.findByEmail(email);

        assertTrue(result.isPresent());
        Reader foundReader = result.get();
        assertEquals(testReader.getId(), foundReader.getId());
        assertEquals(testReader.getName(), foundReader.getName());
        assertEquals(testReader.getEmail(), foundReader.getEmail());
        assertEquals(testReader.getRegistrationDate(), foundReader.getRegistrationDate());

        verify(session).execute(any(BoundStatement.class));
    }

    @Test
    void testFindByEmail_NotFound() {
        String email = "nonexistent@example.com";
        when(resultSet.one()).thenReturn(null);

        Optional<Reader> result = readerDao.findByEmail(email);

        assertFalse(result.isPresent());
        verify(session).execute(any(BoundStatement.class));
    }

    @Test
    void testFindAll() {
        setupRowMock();
        when(resultSet.all()).thenReturn(List.of(row));

        List<Reader> result = readerDao.findAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        Reader foundReader = result.get(0);
        assertEquals(testReader.getId(), foundReader.getId());
        assertEquals(testReader.getName(), foundReader.getName());

        verify(session).execute(any(BoundStatement.class));
    }

    @Test
    void testFindAll_EmptyResult() {
        when(resultSet.all()).thenReturn(Collections.emptyList());

        List<Reader> result = readerDao.findAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(session).execute(any(BoundStatement.class));
    }

    @Test
    void testUpdate_Success() {
        readerDao.update(testReader);

        verify(session).execute(any(BatchStatement.class));
    }

    @Test
    void testDelete_Success() {
        readerDao.delete(testReader);

        verify(session).execute(any(BatchStatement.class));
    }

    @Test
    void testSave_BatchFailure() {
        when(resultSet.wasApplied()).thenReturn(false);

        assertThrows(PersistenceException.class, () -> readerDao.save(testReader));
    }

    @Test
    void testUpdate_BatchFailure() {
        when(resultSet.wasApplied()).thenReturn(false);

        assertThrows(PersistenceException.class, () -> readerDao.update(testReader));
    }

    @Test
    void testDelete_BatchFailure() {
        when(resultSet.wasApplied()).thenReturn(false);

        assertThrows(PersistenceException.class, () -> readerDao.delete(testReader));
    }

    private void setupRowMock() {
        com.datastax.driver.core.LocalDate cassandraDate =
            com.datastax.driver.core.LocalDate.fromYearMonthDay(2024, 1, 15);

        when(row.getColumnDefinitions()).thenReturn(columnDefinitions);
        when(columnDefinitions.contains("id")).thenReturn(true);
        lenient().when(columnDefinitions.contains("reader_id")).thenReturn(false);
        when(row.getUUID("id")).thenReturn(testReader.getId());
        when(row.getString("name")).thenReturn(testReader.getName());
        when(row.getString("email")).thenReturn(testReader.getEmail());
        when(row.getDate("registration_date")).thenReturn(cassandraDate);
    }
}
