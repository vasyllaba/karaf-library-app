package ua.nix.laba.library.persistence.dao.impl;

import com.datastax.driver.core.BatchStatement;
import com.datastax.driver.core.BoundStatement;
import com.datastax.driver.core.PreparedStatement;
import com.datastax.driver.core.ResultSet;
import com.datastax.driver.core.Row;
import com.datastax.driver.core.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.nix.laba.library.api.dao.ReaderDao;
import ua.nix.laba.library.api.entity.Reader;
import ua.nix.laba.library.persistence.config.CassandraConfig;
import ua.nix.laba.library.persistence.util.CassandraUtil;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static ua.nix.laba.library.persistence.util.CassandraUtil.isSuccessOrThrow;

public class ReaderDaoImpl implements ReaderDao {
    private static final Logger LOGGER = LoggerFactory.getLogger(ReaderDaoImpl.class);

    private CassandraConfig cassandraConfig;

    private PreparedStatement insertReader;
    private PreparedStatement insertReaderByEmail;
    private PreparedStatement updateReader;
    private PreparedStatement updateReaderByEmail;
    private PreparedStatement selectReaderById;
    private PreparedStatement selectReaderByEmail;
    private PreparedStatement selectAllReaders;
    private PreparedStatement deleteReaderById;
    private PreparedStatement deleteReaderByEmail;

    public void init() {
        Session session = cassandraConfig.getSession();

        insertReader = session.prepare(
            "INSERT INTO readers (id, name, email, registration_date) VALUES (?, ?, ?, ?)");
        insertReaderByEmail = session.prepare(
            "INSERT INTO readers_by_email (email, reader_id, name, registration_date) VALUES (?, ?, ?, ?)");

        updateReader = session.prepare("UPDATE readers SET name = ? WHERE id = ?");
        updateReaderByEmail = session.prepare("UPDATE readers_by_email SET name = ? WHERE email = ?");

        selectReaderById = session.prepare("SELECT * FROM readers WHERE id = ?");
        selectReaderByEmail = session.prepare("SELECT * FROM readers_by_email WHERE email = ?");
        selectAllReaders = session.prepare("SELECT * FROM readers");

        deleteReaderById = session.prepare("DELETE FROM readers WHERE id = ?");
        deleteReaderByEmail = session.prepare("DELETE FROM readers_by_email WHERE email = ?");

        LOGGER.info("ReaderDaoImpl initialized with prepared statements");
    }

    @Override
    public void save(Reader reader) {
        BoundStatement insertBoundStatement = insertReader.bind(
            reader.getId(), reader.getName(), reader.getEmail(), CassandraUtil.toCassandraDate(reader.getRegistrationDate()));
        BoundStatement insertReaderByEmailBoundStatement = insertReaderByEmail.bind(
            reader.getEmail(), reader.getId(), reader.getName(), CassandraUtil.toCassandraDate(reader.getRegistrationDate()));

        BatchStatement batch = new BatchStatement(BatchStatement.Type.UNLOGGED)
            .add(insertBoundStatement)
            .add(insertReaderByEmailBoundStatement);

        isSuccessOrThrow(cassandraConfig.getSession().execute(batch));
        LOGGER.debug("Reader saved with id: {}", reader.getId());
    }

    @Override
    public Optional<Reader> findById(UUID id) {
        LOGGER.debug("Finding reader by id: {}", id);
        Row result = cassandraConfig.getSession()
            .execute(selectReaderById.bind(id))
            .one();

        return Optional.ofNullable(
            CassandraUtil.mapRowToReader(result));
    }

    @Override
    public Optional<Reader> findByEmail(String email) {
        LOGGER.debug("Finding reader by email: {}", email);
        Row result = cassandraConfig.getSession()
            .execute(selectReaderByEmail.bind(email))
            .one();

        return Optional.ofNullable(
            CassandraUtil.mapRowToReader(result));
    }

    @Override
    public List<Reader> findAll() {
        LOGGER.debug("Finding all readers");
        ResultSet result = cassandraConfig.getSession()
            .execute(selectAllReaders.bind());

        return result.all()
            .stream()
            .map(CassandraUtil::mapRowToReader)
            .collect(Collectors.toList());
    }

    @Override
    public void update(Reader reader) {
        BoundStatement updateBoundStatement = updateReader.bind(
            reader.getName(), reader.getId());
        BoundStatement updateReaderByEmailBoundStatement = updateReaderByEmail.bind(
            reader.getName(), reader.getEmail());

        BatchStatement batch = new BatchStatement(BatchStatement.Type.UNLOGGED)
            .add(updateBoundStatement)
            .add(updateReaderByEmailBoundStatement);

        isSuccessOrThrow(cassandraConfig.getSession().execute(batch));
        LOGGER.debug("Updated reader: {}", reader.getId());
    }

    @Override
    public void delete(Reader reader) {
        BatchStatement batch = new BatchStatement(BatchStatement.Type.UNLOGGED)
            .add(deleteReaderById.bind(reader.getId()))
            .add(deleteReaderByEmail.bind(reader.getEmail()));

        isSuccessOrThrow(cassandraConfig.getSession().execute(batch));
        LOGGER.debug("Reader deleted: {}", reader.getId());
    }

    public void setCassandraConfig(CassandraConfig cassandraConfig) {
        this.cassandraConfig = cassandraConfig;
    }
}
