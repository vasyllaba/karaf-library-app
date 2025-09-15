package ua.nix.laba.library.rest.mapper;

import ua.nix.laba.library.api.dto.BookRequestDto;
import ua.nix.laba.library.api.dto.BookResponseDto;
import ua.nix.laba.library.api.dto.ErrorResponseDto;
import ua.nix.laba.library.api.dto.LoanResponseDto;
import ua.nix.laba.library.api.dto.ReaderRequestDto;
import ua.nix.laba.library.api.dto.ReaderResponseDto;
import ua.nix.laba.library.api.entity.Book;
import ua.nix.laba.library.api.entity.Loan;
import ua.nix.laba.library.api.entity.Reader;
import java.time.LocalDate;
import java.util.UUID;

public final class DtoMapper {

    private DtoMapper() {
    }

    public static BookResponseDto toBookResponseDto(Book book) {
        return new BookResponseDto(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.isAvailable()
        );
    }

    public static Book toBookEntity(BookRequestDto dto) {
        Book book = new Book();
        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setIsbn(dto.getIsbn());
        return book;
    }

    public static Book toBookEntity(BookRequestDto dto, UUID id, boolean available) {
        Book book = toBookEntity(dto);
        book.setId(id);
        book.setAvailable(available);
        return book;
    }

    public static ReaderResponseDto toReaderResponseDto(Reader reader) {
        return new ReaderResponseDto(
                reader.getId(),
                reader.getName(),
                reader.getEmail(),
                reader.getRegistrationDate()
        );
    }

    public static Reader toReaderEntity(ReaderRequestDto dto) {
        Reader reader = new Reader();
        reader.setName(dto.getName());
        reader.setEmail(dto.getEmail());
        return reader;
    }

    public static Reader toReaderEntity(ReaderRequestDto dto, UUID id, LocalDate registrationDate) {
        Reader reader = toReaderEntity(dto);
        reader.setId(id);
        reader.setRegistrationDate(registrationDate);
        return reader;
    }

    public static LoanResponseDto toLoanResponseDto(Loan loan) {
        return new LoanResponseDto(
                loan.getId(),
                loan.getBookId(),
                loan.getReaderId(),
                loan.getLoanDate(),
                loan.getReturnDate(),
                loan.getStatus() != null ? loan.getStatus().getValue() : null
        );
    }

    public static ErrorResponseDto toErrorResponseDto(String error, String message, int status) {
        return new ErrorResponseDto(error, message, status);
    }
}
