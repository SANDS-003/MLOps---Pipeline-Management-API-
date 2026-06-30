package com.mlops.api.mapper;

import com.mlops.api.exception.WorkspaceNotEmptyException;
import com.mlops.api.model.ErrorResponse;

import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

// An ExceptionMapper's job is basically: "if this specific exception gets
// thrown anywhere in the app, catch it here and turn it into a proper HTTP
// response instead of letting the server crash with a stack trace."
//
// @Provider tells Jersey "hey, scan this class and register it automatically"
// so we never have to wire it up manually anywhere.
//
// This one handles Part 5.1: deleting a workspace that still has models -> 409 Conflict.
@Provider
public class WorkspaceNotEmptyExceptionMapper implements ExceptionMapper<WorkspaceNotEmptyException> {

    // @Context lets Jersey inject useful request info for us, like the URL path,
    // without us having to pass it around manually.
    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(WorkspaceNotEmptyException exception) {
        ErrorResponse error = new ErrorResponse(
                409,
                "Conflict",
                exception.getMessage(),
                uriInfo != null ? uriInfo.getPath() : null
        );
        return Response.status(Response.Status.CONFLICT)
                .entity(error)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
