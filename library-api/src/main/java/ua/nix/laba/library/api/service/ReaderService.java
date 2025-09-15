package ua.nix.laba.library.api.service;

import ua.nix.laba.library.api.entity.Reader;
import java.util.List;
import java.util.UUID;

public interface ReaderService {
    Reader createReader(Reader reader);
    Reader updateReader(Reader reader);
    void deleteReader(UUID readerId);
    Reader findReaderById(UUID readerId);
    Reader findReaderByEmail(String email);
    List<Reader> getAllReaders();
}
