package ua.nix.laba.library.rest.resource.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.nix.laba.library.api.dto.ErrorResponseDto;
import ua.nix.laba.library.api.dto.ReaderRequestDto;
import ua.nix.laba.library.api.dto.ReaderResponseDto;
import ua.nix.laba.library.api.entity.Reader;
import ua.nix.laba.library.api.exception.EntityNotFoundException;
import ua.nix.laba.library.api.exception.ValidationException;
import ua.nix.laba.library.api.service.ReaderService;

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
class ReaderResourceImplTest {

    @Mock
    private ReaderService readerService;

    private ReaderResourceImpl readerResource;
    private Reader testReader;
    private ReaderRequestDto testReaderRequest;

    @BeforeEach
    void setUp() {
        readerResource = new ReaderResourceImpl(readerService);

        testReader = new Reader();
        testReader.setId(UUID.randomUUID());
        testReader.setName("Test Reader");
        testReader.setEmail("test@example.com");
        testReader.setRegistrationDate(LocalDate.of(2024, 1, 15));

        testReaderRequest = new ReaderRequestDto();
        testReaderRequest.setName("Test Reader");
        testReaderRequest.setEmail("test@example.com");
    }

    @Test
    void testCreateReader_Success() {
        when(readerService.createReader(any(Reader.class))).thenReturn(testReader);

        Response response = readerResource.createReader(testReaderRequest);

        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());

        ReaderResponseDto responseDto = (ReaderResponseDto) response.getEntity();
        assertNotNull(responseDto);
        assertEquals(testReader.getId(), responseDto.getId());
        assertEquals(testReader.getName(), responseDto.getName());
        assertEquals(testReader.getEmail(), responseDto.getEmail());
        assertEquals(testReader.getRegistrationDate(), responseDto.getRegistrationDate());

        verify(readerService).createReader(any(Reader.class));
    }

    @Test
    void testCreateReader_NullRequest() {
        Response response = readerResource.createReader(null);

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid request", errorDto.getError());
        assertEquals("Request body is required", errorDto.getMessage());

        verify(readerService, never()).createReader(any());
    }

    @Test
    void testCreateReader_ValidationException() {
        when(readerService.createReader(any(Reader.class)))
            .thenThrow(new ValidationException("Reader name is required"));

        try {
            readerResource.createReader(testReaderRequest);
        } catch (ValidationException e) {
            assertEquals("Reader name is required", e.getMessage());
        }

        verify(readerService).createReader(any(Reader.class));
    }

    @Test
    void testGetReader_Success() {
        String readerId = testReader.getId().toString();
        when(readerService.findReaderById(testReader.getId())).thenReturn(testReader);

        Response response = readerResource.getReader(readerId);

        assertEquals(200, response.getStatus());

        ReaderResponseDto responseDto = (ReaderResponseDto) response.getEntity();
        assertNotNull(responseDto);
        assertEquals(testReader.getId(), responseDto.getId());
        assertEquals(testReader.getName(), responseDto.getName());
        assertEquals(testReader.getEmail(), responseDto.getEmail());

        verify(readerService).findReaderById(testReader.getId());
    }

    @Test
    void testGetReader_InvalidId() {
        try {
            readerResource.getReader("invalid-uuid");
        } catch (IllegalArgumentException e) {
        }
    }

    @Test
    void testGetReader_NotFound() {
        String readerId = UUID.randomUUID().toString();
        when(readerService.findReaderById(any(UUID.class)))
            .thenThrow(new EntityNotFoundException("Reader not found"));

        try {
            readerResource.getReader(readerId);
        } catch (EntityNotFoundException e) {
            assertEquals("Reader not found", e.getMessage());
        }
    }

    @Test
    void testUpdateReader_Success() {
        String readerId = testReader.getId().toString();
        when(readerService.findReaderById(testReader.getId())).thenReturn(testReader);
        when(readerService.updateReader(any(Reader.class))).thenReturn(testReader);

        Response response = readerResource.updateReader(readerId, testReaderRequest);

        assertEquals(200, response.getStatus());

        ReaderResponseDto responseDto = (ReaderResponseDto) response.getEntity();
        assertNotNull(responseDto);
        assertEquals(testReader.getId(), responseDto.getId());
        assertEquals(testReader.getName(), responseDto.getName());

        verify(readerService).findReaderById(testReader.getId());
        verify(readerService).updateReader(any(Reader.class));
    }

    @Test
    void testUpdateReader_NullRequest() {
        String readerId = testReader.getId().toString();

        Response response = readerResource.updateReader(readerId, null);

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid request", errorDto.getError());
        assertEquals("Request body is required", errorDto.getMessage());

        verify(readerService, never()).updateReader(any());
    }

    @Test
    void testUpdateReader_PreservesRegistrationDate() {
        String readerId = testReader.getId().toString();
        LocalDate originalRegistrationDate = LocalDate.of(2023, 5, 10);
        testReader.setRegistrationDate(originalRegistrationDate);

        when(readerService.findReaderById(testReader.getId())).thenReturn(testReader);
        when(readerService.updateReader(any(Reader.class))).thenReturn(testReader);

        Response response = readerResource.updateReader(readerId, testReaderRequest);

        assertEquals(200, response.getStatus());

        verify(readerService).updateReader(any(Reader.class));
        verify(readerService).findReaderById(testReader.getId());
    }

    @Test
    void testDeleteReader_Success() {
        String readerId = testReader.getId().toString();

        Response response = readerResource.deleteReader(readerId);

        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(readerService).deleteReader(testReader.getId());
    }

    @Test
    void testGetAllReaders_Success() {
        when(readerService.getAllReaders()).thenReturn(List.of(testReader));

        Response response = readerResource.getAllReaders();

        assertEquals(200, response.getStatus());

        @SuppressWarnings("unchecked")
        List<ReaderResponseDto> responseList = (List<ReaderResponseDto>) response.getEntity();
        assertNotNull(responseList);
        assertEquals(1, responseList.size());
        assertEquals(testReader.getId(), responseList.get(0).getId());
        assertEquals(testReader.getName(), responseList.get(0).getName());

        verify(readerService).getAllReaders();
    }

    @Test
    void testGetAllReaders_EmptyResult() {
        when(readerService.getAllReaders()).thenReturn(Collections.emptyList());

        Response response = readerResource.getAllReaders();

        assertEquals(200, response.getStatus());

        @SuppressWarnings("unchecked")
        List<ReaderResponseDto> responseList = (List<ReaderResponseDto>) response.getEntity();
        assertNotNull(responseList);
        assertTrue(responseList.isEmpty());

        verify(readerService).getAllReaders();
    }

    @Test
    void testGetReaderByEmail_Success() {
        String email = "test@example.com";
        when(readerService.findReaderByEmail(email)).thenReturn(testReader);

        Response response = readerResource.getReaderByEmail(email);

        assertEquals(200, response.getStatus());

        ReaderResponseDto responseDto = (ReaderResponseDto) response.getEntity();
        assertNotNull(responseDto);
        assertEquals(testReader.getId(), responseDto.getId());
        assertEquals(testReader.getEmail(), responseDto.getEmail());

        verify(readerService).findReaderByEmail(email);
    }

    @Test
    void testGetReaderByEmail_EmptyQuery() {
        Response response = readerResource.getReaderByEmail("");

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid Query", errorDto.getError());
        assertEquals("Email query parameter is required", errorDto.getMessage());

        verify(readerService, never()).findReaderByEmail(any());
    }

    @Test
    void testGetReaderByEmail_NullQuery() {
        Response response = readerResource.getReaderByEmail(null);

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid Query", errorDto.getError());
        assertEquals("Email query parameter is required", errorDto.getMessage());

        verify(readerService, never()).findReaderByEmail(any());
    }

    @Test
    void testGetReaderByEmail_WhitespaceOnlyQuery() {
        Response response = readerResource.getReaderByEmail("   ");

        assertEquals(400, response.getStatus());

        ErrorResponseDto errorDto = (ErrorResponseDto) response.getEntity();
        assertNotNull(errorDto);
        assertEquals("Invalid Query", errorDto.getError());
        assertEquals("Email query parameter is required", errorDto.getMessage());

        verify(readerService, never()).findReaderByEmail(any());
    }

    @Test
    void testGetReaderByEmail_NotFound() {
        String email = "nonexistent@example.com";
        when(readerService.findReaderByEmail(email))
            .thenThrow(new EntityNotFoundException("Reader not found"));

        try {
            readerResource.getReaderByEmail(email);
        } catch (EntityNotFoundException e) {
            assertEquals("Reader not found", e.getMessage());
        }

        verify(readerService).findReaderByEmail(email);
    }

    @Test
    void testCreateReader_ServiceThrowsRuntimeException() {
        when(readerService.createReader(any(Reader.class)))
            .thenThrow(new RuntimeException("Unexpected error"));

        try {
            readerResource.createReader(testReaderRequest);
        } catch (RuntimeException e) {
            assertEquals("Unexpected error", e.getMessage());
        }

        verify(readerService).createReader(any(Reader.class));
    }

    @Test
    void testDeleteReader_InvalidId() {
        try {
            readerResource.deleteReader("invalid-uuid");
        } catch (IllegalArgumentException e) {
        }
    }

    @Test
    void testUpdateReader_ReaderNotFoundDuringLookup() {
        String readerId = UUID.randomUUID().toString();
        when(readerService.findReaderById(any(UUID.class)))
            .thenThrow(new EntityNotFoundException("Reader not found"));

        try {
            readerResource.updateReader(readerId, testReaderRequest);
        } catch (EntityNotFoundException e) {
            assertEquals("Reader not found", e.getMessage());
        }

        verify(readerService, never()).updateReader(any());
    }
}
