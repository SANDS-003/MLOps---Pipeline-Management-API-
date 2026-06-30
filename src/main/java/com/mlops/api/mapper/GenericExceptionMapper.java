package com.mlops.api.mapper;

import com.mlops.api.model.ErrorResponse;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

import java.util.logging.Level;
import java.util.logging.Logger;

// Part 5.4: the "global safety net".
//
// This mapper catches ExceptionMapper<Throwable> - meaning literally ANY
// exception that isn't already handled by one of our more specific mappers
// above (e.g. a NullPointerException we didn't see coming, or a silly bug).
// Without this, a random bug would crash the request and the client would
// see a horrible raw Java stack trace, which is exactly what the coursework
// says we must avoid ("leak-proof" API).
//
// Important: Jersey always picks the MOST SPECIFIC mapper it can find first.
// So if a WorkspaceNotEmptyException is thrown, Jersey uses
// WorkspaceNotEmptyExceptionMapper, not this one - this one is only used
// as a last resort when nothing more specific matches.
@Provider
public class GenericExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOGGER = Logger.getLogger(GenericExceptionMapper.class.getName());

    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(Throwable exception) {

        // If it's a normal JAX-RS exception (like a 404 for an unknown route),
        // just let it keep its original response instead of turning it into a 500.
        if (exception instanceof WebApplicationException) {
            return ((WebApplicationException) exception).getResponse();
        }

        // Log the full error on the server side so we (the developers) can see
        // what actually happened, but we don't send that detail to the client.
        LOGGER.log(Level.SEVERE, "Unexpected error caught by the global safety net", exception);

        ErrorResponse error = new ErrorResponse(
                500,
                "Internal Server Error",
                "Something went wrong on our end. Please try again later.",
                uriInfo != null ? uriInfo.getPath() : null
        );

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(error)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
