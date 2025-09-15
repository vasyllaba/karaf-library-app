package ua.nix.laba.library.api.dao;

import ua.nix.laba.library.api.entity.Reader;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReaderDao {
    void save(Reader reader);
    Optional<Reader> findById(UUID id);
    Optional<Reader> findByEmail(String email);
    List<Reader> findAll();
    void update(Reader reader);
    void delete(Reader reader);
}
