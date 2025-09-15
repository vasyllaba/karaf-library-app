package ua.nix.laba.library.rest.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.nix.laba.library.api.dto.ErrorResponseDto;
import ua.nix.laba.library.api.exception.EntityNotFoundException;
import ua.nix.laba.library.api.exception.InvalidRequest;
import ua.nix.laba.library.api.exception.LibraryException;
import ua.nix.laba.library.api.exception.PersistenceException;
import ua.nix.laba.library.api.exception.ValidationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class GlobalExceptionHandler implements ExceptionMapper<Throwable> {
    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @Override
    public Response toResponse(Throwable exception) {
        LOGGER.debug("Handling exception: {}", exception.getClass().getSimpleName());

        if (exception instanceof EntityNotFoundException) {
            return handleEntityNotFoundException((EntityNotFoundException) exception);
        }

        if (exception instanceof ValidationException) {
            return handleValidationException((ValidationException) exception);
        }

        if (exception instanceof InvalidRequest) {
            return handleInvalidRequestException((InvalidRequest) exception);
        }

        if (exception instanceof PersistenceException) {
            return handlePersistenceException((PersistenceException) exception);
        }

        if (exception instanceof LibraryException) {
            return handleLibraryException((LibraryException) exception);
        }

        if (exception instanceof IllegalArgumentException) {
            return handleIllegalArgumentException((IllegalArgumentException) exception);
        }

        if (exception instanceof NullPointerException) {
            return handleNullPointerException((NullPointerException) exception);
        }

        return handleUnexpectedException(exception);
    }

    private Response handleEntityNotFoundException(EntityNotFoundException exception) {
        LOGGER.warn("Entity not found: {}", exception.getMessage());

        ErrorResponseDto error = createErrorResponse(
                exception.getErrorCode(),
                exception.getMessage(),
                exception.getHttpStatus()
        );

        return Response.status(exception.getHttpStatus()).entity(error).build();
    }

    private Response handleValidationException(ValidationException exception) {
        LOGGER.warn("Validation error: {}", exception.getMessage());

        ErrorResponseDto error = createErrorResponse(
                exception.getErrorCode(),
                exception.getMessage(),
                exception.getHttpStatus()
        );

        return Response.status(exception.getHttpStatus()).entity(error).build();
    }

    private Response handleInvalidRequestException(InvalidRequest exception) {
        LOGGER.warn("Business rule violation: {}", exception.getMessage());

        ErrorResponseDto error = createErrorResponse(
                exception.getErrorCode(),
                exception.getMessage(),
                exception.getHttpStatus()
        );

        return Response.status(exception.getHttpStatus()).entity(error).build();
    }

    private Response handlePersistenceException(PersistenceException exception) {
        LOGGER.error("Persistence error: {}", exception.getMessage(), exception);

        ErrorResponseDto error = createErrorResponse(
                exception.getErrorCode(),
                "A database error occurred. Please try again later.",
                exception.getHttpStatus()
        );

        return Response.status(exception.getHttpStatus()).entity(error).build();
    }

    private Response handleLibraryException(LibraryException exception) {
        LOGGER.warn("Library operation failed: {}", exception.getMessage(), exception);

        ErrorResponseDto error = createErrorResponse(
                exception.getErrorCode(),
                exception.getMessage(),
                exception.getHttpStatus()
        );

        return Response.status(exception.getHttpStatus()).entity(error).build();
    }

    private Response handleIllegalArgumentException(IllegalArgumentException exception) {
        LOGGER.warn("Invalid argument: {}", exception.getMessage());

        String message = exception.getMessage();
        String errorCode = "INVALID_INPUT";

        if (message != null) {
            if (message.toLowerCase().contains("uuid")) {
                message = "Invalid ID format provided";
                errorCode = "INVALID_ID_FORMAT";
            } else if (message.toLowerCase().contains("enum")) {
                message = "Invalid value provided for enumeration field";
                errorCode = "INVALID_ENUM_VALUE";
            }
        } else {
            message = "Invalid input provided";
        }

        ErrorResponseDto error = createErrorResponse(errorCode, message, 400);
        return Response.status(400).entity(error).build();
    }

    private Response handleNullPointerException(NullPointerException exception) {
        LOGGER.error("Null pointer exception occurred", exception);

        ErrorResponseDto error = createErrorResponse(
                "MISSING_REQUIRED_DATA",
                "Required data is missing from the request",
                400
        );

        return Response.status(400).entity(error).build();
    }

    private Response handleUnexpectedException(Throwable exception) {
        LOGGER.error("Unexpected error occurred", exception);

        ErrorResponseDto error = createErrorResponse(
                "INTERNAL_SERVER_ERROR",
                "An unexpected error occurred. Please contact support if the problem persists.",
                500
        );

        return Response.status(500).entity(error).build();
    }

    private ErrorResponseDto createErrorResponse(String errorCode, String message, int status) {
        return new ErrorResponseDto(errorCode, message, status);
    }
}
