package ua.nix.laba.library.api.resource;

import ua.nix.laba.library.api.dto.ReaderRequestDto;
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

@Path("/api/readers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ReaderResource {

    @POST
    Response createReader(ReaderRequestDto request);

    @GET
    @Path("/{id}")
    Response getReader(@PathParam("id") String idStr);

    @PUT
    @Path("/{id}")
    Response updateReader(@PathParam("id") String idStr, ReaderRequestDto request);

    @DELETE
    @Path("/{id}")
    Response deleteReader(@PathParam("id") String idStr);

    @GET
    Response getAllReaders();

    @GET
    @Path("/search/email")
    Response getReaderByEmail(@QueryParam("q") String email);
}
