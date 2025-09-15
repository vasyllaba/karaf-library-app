package ua.nix.laba.library.core.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.nix.laba.library.api.dao.ReaderDao;
import ua.nix.laba.library.api.entity.Reader;
import ua.nix.laba.library.api.exception.EntityNotFoundException;
import ua.nix.laba.library.api.exception.InvalidRequest;
import ua.nix.laba.library.api.exception.ValidationException;
import ua.nix.laba.library.api.service.ReaderService;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

public class ReaderServiceImpl implements ReaderService {
    private static final Logger LOGGER = LoggerFactory.getLogger(ReaderServiceImpl.class);

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private final ReaderDao readerDao;

    public ReaderServiceImpl(ReaderDao readerDao) {
        this.readerDao = readerDao;
    }

    @Override
    public Reader createReader(Reader reader) {
        LOGGER.debug("Creating new reader: {}", reader.getName());

        validateReader(reader);

        if (readerDao.findByEmail(reader.getEmail()).isPresent()) {
            throw new ValidationException("Reader with email already exists: " + reader.getEmail());
        }

        reader.setId(UUID.randomUUID());
        reader.setRegistrationDate(LocalDate.now());
        readerDao.save(reader);

        LOGGER.info("Successfully created reader: {} with ID: {}", reader.getName(), reader.getId());
        return reader;
    }

    @Override
    public Reader updateReader(Reader reader) {
        LOGGER.debug("Updating reader: {}", reader.getId());

        validateReader(reader);

        if (reader.getId() == null) {
            throw new InvalidRequest("Reader ID is required for update operation");
        }

        Reader existingReader = findReaderById(reader.getId());

        if (!existingReader.getEmail().equals(reader.getEmail()) && readerDao.findByEmail(reader.getEmail()).isPresent()) {
            throw new ValidationException("Reader with email already exists: " + reader.getEmail());
        }

        reader.setRegistrationDate(existingReader.getRegistrationDate());

        readerDao.update(reader);
        LOGGER.info("Successfully updated reader: {}", reader.getId());
        return reader;

    }

    @Override
    public void deleteReader(UUID readerId) {
        LOGGER.debug("Deleting reader: {}", readerId);

        if (readerId == null) {
            throw new InvalidRequest("Reader ID is required for delete operation");
        }

        Reader reader = findReaderById(readerId);

        readerDao.delete(reader);
        LOGGER.info("Successfully deleted reader: {} ({})", reader.getName(), readerId);
    }

    @Override
    public Reader findReaderById(UUID readerId) {
        LOGGER.debug("Finding reader by ID: {}", readerId);

        if (readerId == null) {
            throw new InvalidRequest("Reader ID cannot be null") {
            };
        }

        return readerDao.findById(readerId)
                .orElseThrow(() -> new EntityNotFoundException("Reader with ID: " + readerId + " not found"));
    }

    @Override
    public Reader findReaderByEmail(String email) {
        LOGGER.debug("Finding reader by email: {}", email);

        if (email == null || email.trim().isEmpty()) {
            throw new InvalidRequest("Email cannot be null or empty");
        }

        return readerDao.findByEmail(email.trim())
                .orElseThrow(() -> new EntityNotFoundException("Reader with email: '" + email + "' not found"));
    }

    @Override
    public List<Reader> getAllReaders() {
        LOGGER.debug("Retrieving all readers");

        List<Reader> readers = readerDao.findAll();
        LOGGER.debug("Found {} total readers", readers.size());
        return readers;
    }

    private void validateReader(Reader reader) throws ValidationException {
        if (reader == null) {
            throw new ValidationException("Reader cannot be null");
        }

        if (reader.getName() == null || reader.getName().trim().isEmpty()) {
            throw new ValidationException("Reader name is required");
        }

        if (reader.getEmail() == null || reader.getEmail().trim().isEmpty()) {
            throw new ValidationException("Reader email is required");
        }

        reader.setName(reader.getName().trim());
        reader.setEmail(reader.getEmail().trim().toLowerCase());

        if (!EMAIL_PATTERN.matcher(reader.getEmail()).matches()) {
            throw new ValidationException("Invalid email format: " + reader.getEmail());
        }

        if (reader.getName().length() < 2) {
            throw new ValidationException("Reader name must be at least 2 characters long");
        }

        if (reader.getName().length() > 100) {
            throw new ValidationException("Reader name cannot exceed 100 characters");
        }
    }
}
