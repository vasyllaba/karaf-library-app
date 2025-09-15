package ua.nix.laba.library.rest.resource.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.nix.laba.library.api.dto.BookPageResponseDto;
import ua.nix.laba.library.api.dto.BookRequestDto;
import ua.nix.laba.library.api.dto.BookResponseDto;
import ua.nix.laba.library.api.dto.ErrorResponseDto;
import ua.nix.laba.library.api.entity.Book;
import ua.nix.laba.library.api.resource.BookResource;
import ua.nix.laba.library.api.service.BookService;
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

@Path("/api/books")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookResourceImpl implements BookResource {
    private static final Logger LOGGER = LoggerFactory.getLogger(BookResourceImpl.class);

    private final BookService bookService;

    public BookResourceImpl(BookService bookService) {
        this.bookService = bookService;
    }

    @Override
    @POST
    public Response createBook(BookRequestDto request) {
        LOGGER.debug("Creating book: {}", request != null ? request.getTitle() : "null");
        if (request == null) {
            return createErrorResponse("Invalid request", "Request body is required");
        }

        Book createdBook = bookService.createBook(DtoMapper.toBookEntity(request));
        return Response.status(Response.Status.CREATED).entity(DtoMapper.toBookResponseDto(createdBook)).build();
    }

    @Override
    @GET
    @Path("/{id}")
    public Response getBook(@PathParam("id") String idStr) {
        LOGGER.debug("Getting book by ID: {}", idStr);

        Book book = bookService.findBookById(UUID.fromString(idStr));

        return Response.ok(DtoMapper.toBookResponseDto(book)).build();
    }

    @Override
    @PUT
    @Path("/{id}")
    public Response updateBook(@PathParam("id") String idStr, BookRequestDto request) {
        LOGGER.debug("Updating book: {}", idStr);
        if (request == null) {
            return createErrorResponse("Invalid request", "Request body is required");
        }

        UUID id = UUID.fromString(idStr);

        Book existingBook = bookService.findBookById(id);
        Book book = DtoMapper.toBookEntity(request, id, existingBook.isAvailable());

        Book updatedBook = bookService.updateBook(book);
        BookResponseDto response = DtoMapper.toBookResponseDto(updatedBook);

        LOGGER.info("Successfully updated book: {}", id);
        return Response.ok(response).build();
    }

    @Override
    @DELETE
    @Path("/{id}")
    public Response deleteBook(@PathParam("id") String idStr) {
        LOGGER.debug("Deleting book: {}", idStr);

        UUID id = UUID.fromString(idStr);
        bookService.deleteBook(id);

        LOGGER.info("Successfully deleted book: {}", id);
        return Response.noContent().build();
    }

    @Override
    @GET
    public Response getAllBooks() {
        LOGGER.debug("Getting all books");

        List<Book> books = bookService.getAllBooks();
        List<BookResponseDto> response = books.stream()
                .map(DtoMapper::toBookResponseDto)
                .collect(Collectors.toList());

        LOGGER.debug("Found {} books", books.size());
        return Response.ok(response).build();
    }

    @Override
    @GET
    @Path("/search/author")
    public Response searchBooksByAuthor(@QueryParam("q") String author) {
        LOGGER.debug("Searching books by author: {}", author);
        if (author == null || author.trim().isEmpty()) {
            return createErrorResponse("Invalid Query", "Author query parameter is required");
        }

        List<Book> books = bookService.findBooksByAuthor(author);
        List<BookResponseDto> response = books.stream()
                .map(DtoMapper::toBookResponseDto)
                .collect(Collectors.toList());

        LOGGER.debug("Found {} books by author: {}", books.size(), author);
        return Response.ok(response).build();
    }

    @Override
    @GET
    @Path("/search/title")
    public Response searchBooksByTitle(@QueryParam("q") String title) {
        LOGGER.debug("Searching books by title: {}", title);
        if (title == null || title.trim().isEmpty()) {
            return createErrorResponse("Invalid Query", "Title query parameter is required");
        }

        List<Book> books = bookService.findBooksByTitle(title);
        List<BookResponseDto> response = books.stream()
                .map(DtoMapper::toBookResponseDto)
                .collect(Collectors.toList());

        LOGGER.debug("Found {} books by title: {}", books.size(), title);
        return Response.ok(response).build();
    }

    @Override
    @GET
    @Path("/paginated")
    public Response getAllBooksPaginated(@QueryParam("pageToken")  String pageToken, @QueryParam("pageSize")  int pageSize) {
        LOGGER.debug("Getting books paginated, pageToken: {}, pageSize: {}", pageToken, pageSize);

        BookPageResponseDto response = bookService.getAllBooksPaginated(pageToken, pageSize);

        LOGGER.debug("Returning {} books for paginated request", response.getBooks().size());
        return Response.ok(response).build();
    }

    private Response createErrorResponse(String error, String message) {
        ErrorResponseDto errorResponse = DtoMapper.toErrorResponseDto(error, message, 400);
        return Response.status(400).entity(errorResponse).build();
    }
}
