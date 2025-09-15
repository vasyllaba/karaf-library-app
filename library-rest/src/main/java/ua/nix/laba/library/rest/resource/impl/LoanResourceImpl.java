package ua.nix.laba.library.rest.resource.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.nix.laba.library.api.dto.ErrorResponseDto;
import ua.nix.laba.library.api.dto.LoanRequestDto;
import ua.nix.laba.library.api.dto.LoanResponseDto;
import ua.nix.laba.library.api.entity.Loan;
import ua.nix.laba.library.api.resource.LoanResource;
import ua.nix.laba.library.api.service.LoanService;
import ua.nix.laba.library.rest.mapper.DtoMapper;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Path("/api/loans")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LoanResourceImpl implements LoanResource {
    private static final Logger LOGGER = LoggerFactory.getLogger(LoanResourceImpl.class);

    private final LoanService loanService;

    public LoanResourceImpl(LoanService loanService) {
        this.loanService = loanService;
    }

    @Override
    @POST
    public Response createLoan(LoanRequestDto request) {
        LOGGER.debug("Creating loan for book: {} to reader: {}",
                request != null ? request.getBookId() : null,
                request != null ? request.getReaderId() : null);

        if (request == null) {
            return createErrorResponse("Request body is required");
        }

        if (request.getBookId() == null) {
            return createErrorResponse("Book ID is required");
        }

        if (request.getReaderId() == null) {
            return createErrorResponse("Reader ID is required");
        }

        Loan createdLoan = loanService.createLoan(request.getBookId(), request.getReaderId());
        LoanResponseDto response = DtoMapper.toLoanResponseDto(createdLoan);

        LOGGER.info("Successfully created loan with ID: {}", createdLoan.getId());
        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @Override
    @PUT
    @Path("/return")
    public Response returnBook(LoanRequestDto request) {
        LOGGER.debug("Processing book return for book: {} from reader: {}",
                request != null ? request.getBookId() : null,
                request != null ? request.getReaderId() : null);

        if (request == null) {
            return createErrorResponse("Request body is required");
        }

        if (request.getBookId() == null) {
            return createErrorResponse("Book ID is required");
        }

        if (request.getReaderId() == null) {
            return createErrorResponse("Reader ID is required");
        }

        Loan returnedLoan = loanService.returnBook(request.getBookId(), request.getReaderId());
        LoanResponseDto response = DtoMapper.toLoanResponseDto(returnedLoan);

        LOGGER.info("Successfully processed return for loan: {}", returnedLoan.getId());
        return Response.ok(response).build();
    }

    @Override
    @GET
    @Path("/reader/{readerId}")
    public Response getLoansByReader(@PathParam("readerId") String readerIdStr) {
        LOGGER.debug("Getting loans for reader: {}", readerIdStr);

        if (readerIdStr == null || readerIdStr.trim().isEmpty()) {
            return createErrorResponse("Reader ID is required");
        }

        UUID readerId;
        try {
            readerId = UUID.fromString(readerIdStr);
        } catch (IllegalArgumentException e) {
            return createErrorResponse("Invalid reader ID format");
        }

        List<Loan> loans = loanService.getLoansByReader(readerId);
        List<LoanResponseDto> response = loans.stream()
                .map(DtoMapper::toLoanResponseDto)
                .collect(Collectors.toList());

        LOGGER.debug("Found {} loans for reader: {}", loans.size(), readerId);
        return Response.ok(response).build();
    }

    @Override
    @GET
    @Path("/book/{bookId}")
    public Response getLoansByBook(@PathParam("bookId") String bookIdStr) {
        LOGGER.debug("Getting loans for book: {}", bookIdStr);

        if (bookIdStr == null || bookIdStr.trim().isEmpty()) {
            return createErrorResponse("Book ID is required");
        }

        UUID bookId;
        try {
            bookId = UUID.fromString(bookIdStr);
        } catch (IllegalArgumentException e) {
            return createErrorResponse("Invalid book ID format");
        }

        List<Loan> loans = loanService.getLoansByBook(bookId);
        List<LoanResponseDto> response = loans.stream()
                .map(DtoMapper::toLoanResponseDto)
                .collect(Collectors.toList());

        LOGGER.debug("Found {} loans for book: {}", loans.size(), bookId);
        return Response.ok(response).build();
    }

    private Response createErrorResponse(String message) {
        ErrorResponseDto errorResponse = DtoMapper.toErrorResponseDto("Invalid request", message, 400);
        return Response.status(400).entity(errorResponse).build();
    }
}
