package ua.nix.laba.library.api.resource;

import ua.nix.laba.library.api.dto.BookRequestDto;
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

@Path("/api/books")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface BookResource {

    @POST
    Response createBook(BookRequestDto request);

    @GET
    @Path("/{id}")
    Response getBook(@PathParam("id") String idStr);

    @PUT
    @Path("/{id}")
    Response updateBook(@PathParam("id") String idStr, BookRequestDto request);

    @DELETE
    @Path("/{id}")
    Response deleteBook(@PathParam("id") String idStr);

    @GET
    Response getAllBooks();

    @GET
    @Path("/search/author")
    Response searchBooksByAuthor(@QueryParam("q") String author);

    @GET
    @Path("/search/title")
    Response searchBooksByTitle(@QueryParam("q") String title);

    @GET
    @Path("/paginated")
    Response getAllBooksPaginated(@QueryParam("pageToken") String pageToken,
                                  @QueryParam("pageSize") int pageSize);
}
