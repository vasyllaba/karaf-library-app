package ua.nix.laba.library.core.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.nix.laba.library.api.dao.ReaderDao;
import ua.nix.laba.library.api.entity.Reader;
import ua.nix.laba.library.api.exception.EntityNotFoundException;
import ua.nix.laba.library.api.exception.InvalidRequest;
import ua.nix.laba.library.api.exception.ValidationException;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReaderServiceImplTest {

    @Mock
    private ReaderDao readerDao;

    private ReaderServiceImpl readerService;
    private Reader testReader;

    @BeforeEach
    void setUp() {
        readerService = new ReaderServiceImpl(readerDao);

        testReader = new Reader();
        testReader.setId(UUID.randomUUID());
        testReader.setName("Test Reader");
        testReader.setEmail("test@example.com");
        testReader.setRegistrationDate(LocalDate.of(2024, 1, 15));

        lenient().doNothing().when(readerDao).save(any(Reader.class));
        lenient().doNothing().when(readerDao).update(any(Reader.class));
        lenient().doNothing().when(readerDao).delete(any(Reader.class));
    }

    @Test
    void testCreateReader_Success() {
        Reader newReader = new Reader();
        newReader.setName("New Reader");
        newReader.setEmail("new@example.com");

        when(readerDao.findByEmail("new@example.com")).thenReturn(Optional.empty());

        Reader result = readerService.createReader(newReader);

        assertNotNull(result);
        assertNotNull(result.getId());
        assertNotNull(result.getRegistrationDate());
        assertEquals("New Reader", result.getName());
        assertEquals("new@example.com", result.getEmail());
        verify(readerDao).findByEmail("new@example.com");
        verify(readerDao).save(result);
    }

    @Test
    void testCreateReader_NullReader() {
        assertThrows(NullPointerException.class, () -> readerService.createReader(null));
        verify(readerDao, never()).save(any());
    }

    @Test
    void testCreateReader_EmptyName() {
        Reader reader = new Reader();
        reader.setName("");
        reader.setEmail("test@example.com");

        assertThrows(ValidationException.class, () -> readerService.createReader(reader));
        verify(readerDao, never()).save(any());
    }

    @Test
    void testCreateReader_NullName() {
        Reader reader = new Reader();
        reader.setName(null);
        reader.setEmail("test@example.com");

        assertThrows(ValidationException.class, () -> readerService.createReader(reader));
        verify(readerDao, never()).save(any());
    }

    @Test
    void testCreateReader_EmptyEmail() {
        Reader reader = new Reader();
        reader.setName("Test Reader");
        reader.setEmail("");

        assertThrows(ValidationException.class, () -> readerService.createReader(reader));
        verify(readerDao, never()).save(any());
    }

    @Test
    void testCreateReader_InvalidEmailFormat() {
        Reader reader = new Reader();
        reader.setName("Test Reader");
        reader.setEmail("invalid-email");

        assertThrows(ValidationException.class, () -> readerService.createReader(reader));
        verify(readerDao, never()).save(any());
    }

    @Test
    void testCreateReader_NameTooShort() {
        Reader reader = new Reader();
        reader.setName("A");
        reader.setEmail("test@example.com");

        assertThrows(ValidationException.class, () -> readerService.createReader(reader));
        verify(readerDao, never()).save(any());
    }

    @Test
    void testCreateReader_NameTooLong() {
        Reader reader = new Reader();
        reader.setEmail("test@example.com");

        assertThrows(ValidationException.class, () -> readerService.createReader(reader));
        verify(readerDao, never()).save(any());
    }

    @Test
    void testCreateReader_EmailAlreadyExists() {
        Reader newReader = new Reader();
        newReader.setName("New Reader");
        newReader.setEmail("existing@example.com");

        when(readerDao.findByEmail("existing@example.com")).thenReturn(Optional.of(testReader));

        assertThrows(ValidationException.class, () -> readerService.createReader(newReader));
        verify(readerDao, never()).save(any());
    }

    @Test
    void testCreateReader_EmailNormalization() {
        Reader reader = new Reader();
        reader.setName("Test Reader");
        reader.setEmail("  TEST@EXAMPLE.COM  ");

        when(readerDao.findByEmail("test@example.com")).thenReturn(Optional.empty());

        Reader result = readerService.createReader(reader);

        assertEquals("test@example.com", result.getEmail());
        verify(readerDao).findByEmail("test@example.com");
        verify(readerDao).save(result);
    }

    @Test
    void testCreateReader_NameTrimming() {
        Reader reader = new Reader();
        reader.setName("  Test Reader  ");
        reader.setEmail("test@example.com");

        when(readerDao.findByEmail("test@example.com")).thenReturn(Optional.empty());

        Reader result = readerService.createReader(reader);

        assertEquals("Test Reader", result.getName());
        verify(readerDao).save(result);
    }

    @Test
    void testUpdateReader_Success() {
        Reader existingReader = new Reader();
        existingReader.setId(testReader.getId());
        existingReader.setName("Updated Reader");
        existingReader.setEmail("test@example.com");
        existingReader.setRegistrationDate(LocalDate.of(2024, 1, 15));

        when(readerDao.findById(testReader.getId())).thenReturn(Optional.of(testReader));
        lenient().when(readerDao.findByEmail("test@example.com")).thenReturn(Optional.of(testReader));

        Reader result = readerService.updateReader(existingReader);

        assertNotNull(result);
        assertEquals("Updated Reader", result.getName());
        assertEquals(LocalDate.of(2024, 1, 15), result.getRegistrationDate());
        verify(readerDao).update(result);
    }

    @Test
    void testUpdateReader_NullId() {
        Reader reader = new Reader();
        reader.setName("Test Reader");
        reader.setEmail("test@example.com");

        assertThrows(InvalidRequest.class, () -> readerService.updateReader(reader));
        verify(readerDao, never()).update(any());
    }

    @Test
    void testUpdateReader_ReaderNotFound() {
        Reader reader = new Reader();
        reader.setId(UUID.randomUUID());
        reader.setName("Test Reader");
        reader.setEmail("test@example.com");

        when(readerDao.findById(reader.getId())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> readerService.updateReader(reader));
        verify(readerDao, never()).update(any());
    }

    @Test
    void testUpdateReader_EmailAlreadyExistsForOtherReader() {
        Reader otherReader = new Reader();
        otherReader.setId(UUID.randomUUID());
        otherReader.setEmail("other@example.com");

        Reader updateReader = new Reader();
        updateReader.setId(testReader.getId());
        updateReader.setName("Updated Reader");
        updateReader.setEmail("other@example.com");

        when(readerDao.findById(testReader.getId())).thenReturn(Optional.of(testReader));
        when(readerDao.findByEmail("other@example.com")).thenReturn(Optional.of(otherReader));

        assertThrows(ValidationException.class, () -> readerService.updateReader(updateReader));
        verify(readerDao, never()).update(any());
    }

    @Test
    void testDeleteReader_Success() {
        UUID readerId = testReader.getId();
        when(readerDao.findById(readerId)).thenReturn(Optional.of(testReader));

        readerService.deleteReader(readerId);

        verify(readerDao).findById(readerId);
        verify(readerDao).delete(testReader);
    }

    @Test
    void testDeleteReader_NullId() {
        assertThrows(InvalidRequest.class, () -> readerService.deleteReader(null));
        verify(readerDao, never()).delete(any());
    }

    @Test
    void testDeleteReader_ReaderNotFound() {
        UUID readerId = UUID.randomUUID();
        when(readerDao.findById(readerId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> readerService.deleteReader(readerId));
        verify(readerDao, never()).delete(any());
    }

    @Test
    void testFindReaderById_Success() {
        UUID readerId = testReader.getId();
        when(readerDao.findById(readerId)).thenReturn(Optional.of(testReader));

        Reader result = readerService.findReaderById(readerId);

        assertNotNull(result);
        assertEquals(testReader.getId(), result.getId());
        verify(readerDao).findById(readerId);
    }

    @Test
    void testFindReaderById_NullId() {
        assertThrows(InvalidRequest.class, () -> readerService.findReaderById(null));
    }

    @Test
    void testFindReaderById_NotFound() {
        UUID readerId = UUID.randomUUID();
        when(readerDao.findById(readerId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> readerService.findReaderById(readerId));
    }

    @Test
    void testFindReaderByEmail_Success() {
        String email = testReader.getEmail();
        when(readerDao.findByEmail(email)).thenReturn(Optional.of(testReader));

        Reader result = readerService.findReaderByEmail(email);

        assertNotNull(result);
        assertEquals(testReader.getEmail(), result.getEmail());
        verify(readerDao).findByEmail(email);
    }

    @Test
    void testFindReaderByEmail_EmptyEmail() {
        assertThrows(InvalidRequest.class, () -> readerService.findReaderByEmail(""));
        verify(readerDao, never()).findByEmail(anyString());
    }

    @Test
    void testFindReaderByEmail_NullEmail() {
        assertThrows(InvalidRequest.class, () -> readerService.findReaderByEmail(null));
        verify(readerDao, never()).findByEmail(anyString());
    }

    @Test
    void testFindReaderByEmail_NotFound() {
        String email = "notfound@example.com";
        when(readerDao.findByEmail(email)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> readerService.findReaderByEmail(email));
    }

    @Test
    void testFindReaderByEmail_EmailTrimming() {
        String email = "  test@example.com  ";
        when(readerDao.findByEmail("test@example.com")).thenReturn(Optional.of(testReader));

        Reader result = readerService.findReaderByEmail(email);

        assertNotNull(result);
        verify(readerDao).findByEmail("test@example.com");
    }

    @Test
    void testGetAllReaders_Success() {
        when(readerDao.findAll()).thenReturn(List.of(testReader));

        List<Reader> result = readerService.getAllReaders();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testReader.getId(), result.get(0).getId());
        verify(readerDao).findAll();
    }

    @Test
    void testGetAllReaders_EmptyResult() {
        when(readerDao.findAll()).thenReturn(Collections.emptyList());

        List<Reader> result = readerService.getAllReaders();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(readerDao).findAll();
    }

    @Test
    void testValidEmailFormats() {
        String[] validEmails = {
            "test@example.com",
            "user.name@example.com",
            "user+tag@example.co.uk",
            "123@example.org"
        };

        for (String email : validEmails) {
            Reader reader = new Reader();
            reader.setName("Test Reader");
            reader.setEmail(email);

            when(readerDao.findByEmail(email)).thenReturn(Optional.empty());

            Reader result = readerService.createReader(reader);
            assertEquals(email, result.getEmail());
        }
    }

    @Test
    void testInvalidEmailFormats() {
        String[] invalidEmails = {
            "invalid-email",
            "@example.com",
            "test@",
            "test.example.com",
            "test@.com",
            "test@example.",
            ""
        };

        for (String email : invalidEmails) {
            Reader reader = new Reader();
            reader.setName("Test Reader");
            reader.setEmail(email);

            assertThrows(ValidationException.class, () -> readerService.createReader(reader));
        }
    }
}
