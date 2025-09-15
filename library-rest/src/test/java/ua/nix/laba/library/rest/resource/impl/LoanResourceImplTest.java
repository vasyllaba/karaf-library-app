package ua.nix.laba.library.rest.resource.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.nix.laba.library.api.constants.LoanStatus;
import ua.nix.laba.library.api.dto.ErrorResponseDto;
import ua.nix.laba.library.api.dto.LoanRequestDto;
import ua.nix.laba.library.api.dto.LoanResponseDto;
import ua.nix.laba.library.api.entity.Loan;
import ua.nix.laba.library.api.exception.BookNotAvailableException;
import ua.nix.laba.library.api.exception.EntityNotFoundException;
import ua.nix.laba.library.api.exception.InvalidLoanOperationException;
import ua.nix.laba.library.api.exception.ValidationException;
import ua.nix.laba.library.api.service.LoanService;

import javax.ws.rs.core.Response;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanResourceImplTest {

    @Mock
    private LoanService loanService;

    private LoanResourceImpl loanResource;
    private Loan testLoan;
    private LoanRequestDto testLoanRequest;

    @BeforeEach
    void setUp() {
        loanResource = new LoanResourceImpl(loanService);

        testLoan = new Loan();
        testLoan.setId(UUID.randomUUID());
        testLoan.setBookId(UUID.randomUUID());
        testLoan.setReaderId(UUID.randomUUID());
        testLoan.setLoanDate(LocalDate.now());
        testLoan.setReturnDate(LocalDate.now().plusDays(14));
        testLoan.setStatus(LoanStatus.ACTIVE);

        testLoanRequest = new LoanRequestDto();
        testLoanRequest.setBookId(testLoan.getBookId());
        testLoanRequest.setReaderId(testLoan.getReaderId());
    }

    @Test
    void testCreateLoan_Success() {
        when(loanService.createLoan(testLoan.getBookId(), testLoan.getReaderId()))
            .thenReturn(testLoan);

        Response response = loanResource.createLoan(testLoanRequest);

        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());

        LoanResponseDto responseDto = (LoanResponseDto) response.getEntity();
        assertNotNull(responseDto);
        assertEquals(testLoan.getId(), responseDto.getId());
        assertEquals(testLoan.getBookId(), responseDto.getBookId());
        assertEquals(testLoan.getReaderId(), responseDto.getReaderId());
        assertEquals(testLoan.getLoanDate(), responseDto.getLoanDate());
        assertEquals(testLoan.getReturnDate(), responseDto.getReturnDate());
        assertEquals(testLoan.getStatus().getValue(), responseDto.getStatus());

        verify(loanService).createLoan(testLoan.getBookId(), testLoan.getReaderId());
    }

    @Test
    void testCreateLoan_NullRequest() {
        Response response = loanResource.createLoan(null);

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid request", errorDto.getError());
        assertEquals("Request body is required", errorDto.getMessage());

        verify(loanService, never()).createLoan(any(), any());
    }

    @Test
    void testCreateLoan_NullBookId() {
        testLoanRequest.setBookId(null);

        Response response = loanResource.createLoan(testLoanRequest);

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid request", errorDto.getError());
        assertEquals("Book ID is required", errorDto.getMessage());

        verify(loanService, never()).createLoan(any(), any());
    }

    @Test
    void testCreateLoan_NullReaderId() {
        testLoanRequest.setReaderId(null);

        Response response = loanResource.createLoan(testLoanRequest);

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid request", errorDto.getError());
        assertEquals("Reader ID is required", errorDto.getMessage());

        verify(loanService, never()).createLoan(any(), any());
    }

    @Test
    void testCreateLoan_BookNotAvailable() {
        when(loanService.createLoan(testLoan.getBookId(), testLoan.getReaderId()))
            .thenThrow(new BookNotAvailableException("Book is not available"));

        try {
            loanResource.createLoan(testLoanRequest);
        } catch (BookNotAvailableException e) {
            assertEquals("Book is not available", e.getMessage());
        }

        verify(loanService).createLoan(testLoan.getBookId(), testLoan.getReaderId());
    }

    @Test
    void testCreateLoan_EntityNotFound() {
        when(loanService.createLoan(testLoan.getBookId(), testLoan.getReaderId()))
            .thenThrow(new EntityNotFoundException("Book not found"));

        try {
            loanResource.createLoan(testLoanRequest);
        } catch (EntityNotFoundException e) {
            assertEquals("Book not found", e.getMessage());
        }

        verify(loanService).createLoan(testLoan.getBookId(), testLoan.getReaderId());
    }

    @Test
    void testReturnBook_Success() {
        testLoan.setStatus(LoanStatus.RETURNED);
        testLoan.setReturnDate(LocalDate.now());

        when(loanService.returnBook(testLoan.getBookId(), testLoan.getReaderId()))
            .thenReturn(testLoan);

        Response response = loanResource.returnBook(testLoanRequest);

        assertEquals(200, response.getStatus());

        LoanResponseDto responseDto = (LoanResponseDto) response.getEntity();
        assertNotNull(responseDto);
        assertEquals(testLoan.getId(), responseDto.getId());
        assertEquals(LoanStatus.RETURNED.getValue(), responseDto.getStatus());

        verify(loanService).returnBook(testLoan.getBookId(), testLoan.getReaderId());
    }

    @Test
    void testReturnBook_NullRequest() {
        Response response = loanResource.returnBook(null);

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid request", errorDto.getError());
        assertEquals("Request body is required", errorDto.getMessage());

        verify(loanService, never()).returnBook(any(), any());
    }

    @Test
    void testReturnBook_NullBookId() {
        testLoanRequest.setBookId(null);

        Response response = loanResource.returnBook(testLoanRequest);

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid request", errorDto.getError());
        assertEquals("Book ID is required", errorDto.getMessage());

        verify(loanService, never()).returnBook(any(), any());
    }

    @Test
    void testReturnBook_NullReaderId() {
        testLoanRequest.setReaderId(null);

        Response response = loanResource.returnBook(testLoanRequest);

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid request", errorDto.getError());
        assertEquals("Reader ID is required", errorDto.getMessage());

        verify(loanService, never()).returnBook(any(), any());
    }

    @Test
    void testReturnBook_NoActiveLoan() {
        when(loanService.returnBook(testLoan.getBookId(), testLoan.getReaderId()))
            .thenThrow(new InvalidLoanOperationException("No active loan found"));

        try {
            loanResource.returnBook(testLoanRequest);
        } catch (InvalidLoanOperationException e) {
            assertEquals("No active loan found", e.getMessage());
        }

        verify(loanService).returnBook(testLoan.getBookId(), testLoan.getReaderId());
    }

    @Test
    void testGetLoansByReader_Success() {
        String readerId = testLoan.getReaderId().toString();
        when(loanService.getLoansByReader(testLoan.getReaderId()))
            .thenReturn(List.of(testLoan));

        Response response = loanResource.getLoansByReader(readerId);

        assertEquals(200, response.getStatus());

        @SuppressWarnings("unchecked")
        List<LoanResponseDto> responseList = (List<LoanResponseDto>) response.getEntity();
        assertNotNull(responseList);
        assertEquals(1, responseList.size());
        assertEquals(testLoan.getId(), responseList.get(0).getId());
        assertEquals(testLoan.getReaderId(), responseList.get(0).getReaderId());

        verify(loanService).getLoansByReader(testLoan.getReaderId());
    }

    @Test
    void testGetLoansByReader_EmptyResult() {
        String readerId = testLoan.getReaderId().toString();
        when(loanService.getLoansByReader(testLoan.getReaderId()))
            .thenReturn(Collections.emptyList());

        Response response = loanResource.getLoansByReader(readerId);

        assertEquals(200, response.getStatus());

        @SuppressWarnings("unchecked")
        List<LoanResponseDto> responseList = (List<LoanResponseDto>) response.getEntity();
        assertNotNull(responseList);
        assertTrue(responseList.isEmpty());

        verify(loanService).getLoansByReader(testLoan.getReaderId());
    }

    @Test
    void testGetLoansByReader_NullId() {
        Response response = loanResource.getLoansByReader(null);

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid request", errorDto.getError());
        assertEquals("Reader ID is required", errorDto.getMessage());

        verify(loanService, never()).getLoansByReader(any());
    }

    @Test
    void testGetLoansByReader_EmptyId() {
        Response response = loanResource.getLoansByReader("");

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid request", errorDto.getError());
        assertEquals("Reader ID is required", errorDto.getMessage());

        verify(loanService, never()).getLoansByReader(any());
    }

    @Test
    void testGetLoansByReader_InvalidUuidFormat() {
        Response response = loanResource.getLoansByReader("invalid-uuid");

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid request", errorDto.getError());
        assertEquals("Invalid reader ID format", errorDto.getMessage());

        verify(loanService, never()).getLoansByReader(any());
    }

    @Test
    void testGetLoansByBook_Success() {
        String bookId = testLoan.getBookId().toString();
        when(loanService.getLoansByBook(testLoan.getBookId()))
            .thenReturn(List.of(testLoan));

        Response response = loanResource.getLoansByBook(bookId);

        assertEquals(200, response.getStatus());

        @SuppressWarnings("unchecked")
        List<LoanResponseDto> responseList = (List<LoanResponseDto>) response.getEntity();
        assertNotNull(responseList);
        assertEquals(1, responseList.size());
        assertEquals(testLoan.getId(), responseList.get(0).getId());
        assertEquals(testLoan.getBookId(), responseList.get(0).getBookId());

        verify(loanService).getLoansByBook(testLoan.getBookId());
    }

    @Test
    void testGetLoansByBook_EmptyResult() {
        String bookId = testLoan.getBookId().toString();
        when(loanService.getLoansByBook(testLoan.getBookId()))
            .thenReturn(Collections.emptyList());

        Response response = loanResource.getLoansByBook(bookId);

        assertEquals(200, response.getStatus());

        @SuppressWarnings("unchecked")
        List<LoanResponseDto> responseList = (List<LoanResponseDto>) response.getEntity();
        assertNotNull(responseList);
        assertTrue(responseList.isEmpty());

        verify(loanService).getLoansByBook(testLoan.getBookId());
    }

    @Test
    void testGetLoansByBook_NullId() {
        Response response = loanResource.getLoansByBook(null);

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid request", errorDto.getError());
        assertEquals("Book ID is required", errorDto.getMessage());

        verify(loanService, never()).getLoansByBook(any());
    }

    @Test
    void testGetLoansByBook_EmptyId() {
        Response response = loanResource.getLoansByBook("");

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid request", errorDto.getError());
        assertEquals("Book ID is required", errorDto.getMessage());

        verify(loanService, never()).getLoansByBook(any());
    }

    @Test
    void testGetLoansByBook_InvalidUuidFormat() {
        Response response = loanResource.getLoansByBook("invalid-uuid");

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid request", errorDto.getError());
        assertEquals("Invalid book ID format", errorDto.getMessage());

        verify(loanService, never()).getLoansByBook(any());
    }

    @Test
    void testGetLoansByReader_ReaderNotFound() {
        String readerId = UUID.randomUUID().toString();
        when(loanService.getLoansByReader(any(UUID.class)))
            .thenThrow(new EntityNotFoundException("Reader not found"));

        try {
            loanResource.getLoansByReader(readerId);
        } catch (EntityNotFoundException e) {
            assertEquals("Reader not found", e.getMessage());
        }
    }

    @Test
    void testGetLoansByBook_BookNotFound() {
        String bookId = UUID.randomUUID().toString();
        when(loanService.getLoansByBook(any(UUID.class)))
            .thenThrow(new EntityNotFoundException("Book not found"));

        try {
            loanResource.getLoansByBook(bookId);
        } catch (EntityNotFoundException e) {
            assertEquals("Book not found", e.getMessage());
        }
    }

    @Test
    void testCreateLoan_ValidationException() {
        when(loanService.createLoan(testLoan.getBookId(), testLoan.getReaderId()))
            .thenThrow(new ValidationException("Invalid loan request"));

        try {
            loanResource.createLoan(testLoanRequest);
        } catch (ValidationException e) {
            assertEquals("Invalid loan request", e.getMessage());
        }

        verify(loanService).createLoan(testLoan.getBookId(), testLoan.getReaderId());
    }

    @Test
    void testGetLoansByReader_WhitespaceId() {
        Response response = loanResource.getLoansByReader("   ");

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid request", errorDto.getError());
        assertEquals("Reader ID is required", errorDto.getMessage());

        verify(loanService, never()).getLoansByReader(any());
    }
}
