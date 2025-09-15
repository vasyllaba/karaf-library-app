package ua.nix.laba.library.rest.resource.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.nix.laba.library.api.dto.ErrorResponseDto;
import ua.nix.laba.library.api.dto.ReaderRequestDto;
import ua.nix.laba.library.api.dto.ReaderResponseDto;
import ua.nix.laba.library.api.entity.Reader;
import ua.nix.laba.library.api.resource.ReaderResource;
import ua.nix.laba.library.api.service.ReaderService;
import ua.nix.laba.library.rest.mapper.DtoMapper;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Path("/api/readers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReaderResourceImpl implements ReaderResource {
    private static final Logger LOGGER = LoggerFactory.getLogger(ReaderResourceImpl.class);

    private final ReaderService readerService;

    public ReaderResourceImpl(ReaderService readerService) {
        this.readerService = readerService;
    }

    @Override
    @POST
    public Response createReader(ReaderRequestDto request) {
        LOGGER.debug("Creating reader: {}", request != null ? request.getName() : "null");

        if (request == null) {
            return createErrorResponse("Invalid request", "Request body is required");
        }

        Reader reader = DtoMapper.toReaderEntity(request);
        Reader createdReader = readerService.createReader(reader);
        ReaderResponseDto response = DtoMapper.toReaderResponseDto(createdReader);

        LOGGER.info("Successfully created reader with ID: {}", createdReader.getId());
        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @Override
    @GET
    @Path("/{id}")
    public Response getReader(@PathParam("id") String idStr) {
        LOGGER.debug("Getting reader by ID: {}", idStr);

        UUID id = UUID.fromString(idStr);
        Reader reader = readerService.findReaderById(id);
        ReaderResponseDto response = DtoMapper.toReaderResponseDto(reader);

        return Response.ok(response).build();
    }

    @Override
    @PUT
    @Path("/{id}")
    public Response updateReader(@PathParam("id") String idStr, ReaderRequestDto request) {
        LOGGER.debug("Updating reader: {}", idStr);

        if (request == null) {
            return createErrorResponse("Invalid request", "Request body is required");
        }

        UUID id = UUID.fromString(idStr);

        Reader existingReader = readerService.findReaderById(id);
        Reader reader = DtoMapper.toReaderEntity(request, id, existingReader.getRegistrationDate());

        Reader updatedReader = readerService.updateReader(reader);
        ReaderResponseDto response = DtoMapper.toReaderResponseDto(updatedReader);

        LOGGER.info("Successfully updated reader: {}", id);
        return Response.ok(response).build();
    }

    @Override
    @DELETE
    @Path("/{id}")
    public Response deleteReader(@PathParam("id") String idStr) {
        LOGGER.debug("Deleting reader: {}", idStr);

        UUID id = UUID.fromString(idStr);
        readerService.deleteReader(id);

        LOGGER.info("Successfully deleted reader: {}", id);
        return Response.noContent().build();
    }

    @Override
    @GET
    public Response getAllReaders() {
        LOGGER.debug("Getting all readers");

        List<Reader> readers = readerService.getAllReaders();
        List<ReaderResponseDto> response = readers.stream()
                .map(DtoMapper::toReaderResponseDto)
                .collect(Collectors.toList());

        LOGGER.debug("Found {} readers", readers.size());
        return Response.ok(response).build();
    }

    @Override
    @GET
    @Path("/search/email")
    public Response getReaderByEmail(@QueryParam("q") String email) {
        LOGGER.debug("Getting reader by email: {}", email);

        if (email == null || email.trim().isEmpty()) {
            return createErrorResponse("Invalid Query", "Email query parameter is required");
        }

        Reader reader = readerService.findReaderByEmail(email);
        ReaderResponseDto response = DtoMapper.toReaderResponseDto(reader);

        return Response.ok(response).build();
    }

    private Response createErrorResponse(String error, String message) {
        ErrorResponseDto errorResponse = DtoMapper.toErrorResponseDto(error, message, 400);
        return Response.status(400).entity(errorResponse).build();
    }
}
