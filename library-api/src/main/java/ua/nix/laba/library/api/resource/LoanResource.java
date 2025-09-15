package ua.nix.laba.library.api.resource;

import ua.nix.laba.library.api.dto.LoanRequestDto;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/api/loans")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface LoanResource {

    @POST
    Response createLoan(LoanRequestDto request);

    @PUT
    @Path("/return")
    Response returnBook(LoanRequestDto request);

    @GET
    @Path("/reader/{readerId}")
    Response getLoansByReader(@PathParam("readerId") String readerIdStr);

    @GET
    @Path("/book/{bookId}")
    Response getLoansByBook(@PathParam("bookId") String bookIdStr);

}
