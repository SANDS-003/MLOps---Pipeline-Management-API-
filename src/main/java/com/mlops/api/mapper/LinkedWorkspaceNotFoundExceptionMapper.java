package com.mlops.api.mapper;

import com.mlops.api.exception.LinkedWorkspaceNotFoundException;
import com.mlops.api.model.ErrorResponse;

import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

// Part 5.2: trying to register a model under a workspace that doesn't exist -> 422.
//
// Quick note: 422 isn't one of the built-in constants in Response.Status (only
// the common ones like 404, 409, 403 etc. are predefined), so we just pass the
// number straight in using Response.status(int, String).
@Provider
public class LinkedWorkspaceNotFoundExceptionMapper implements ExceptionMapper<LinkedWorkspaceNotFoundException> {

    private static final int UNPROCESSABLE_ENTITY = 422;

    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(LinkedWorkspaceNotFoundException exception) {
        ErrorResponse error = new ErrorResponse(
                UNPROCESSABLE_ENTITY,
                "Unprocessable Entity",
                exception.getMessage(),
                uriInfo != null ? uriInfo.getPath() : null
        );
        return Response.status(UNPROCESSABLE_ENTITY, "Unprocessable Entity")
                .entity(error)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
