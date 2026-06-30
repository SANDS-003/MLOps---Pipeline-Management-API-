package com.mlops.api.filter;

import javax.annotation.Priority;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

// A "filter" in JAX-RS just runs automatically before and/or after every
// single request, without us having to add any code to the resource classes
// themselves. This one logs:
//  - the method + URL when a request comes IN
//  - the method + URL + final status code when the response goes OUT
//
// This is basically how we can "see" what's happening to the API in the
// console while testing it in Postman (Part 5.5).
@Provider
@Priority(1)
public class LoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger LOGGER = Logger.getLogger(LoggingFilter.class.getName());

    // runs BEFORE the request reaches our resource method
    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String method = requestContext.getMethod();
        String uri = requestContext.getUriInfo().getRequestUri().toString();
        LOGGER.log(Level.INFO, "--> Incoming Request: {0} {1}", new Object[]{method, uri});
    }

    // runs AFTER the resource method has finished, just before the response is sent back
    @Override
    public void filter(ContainerRequestContext requestContext,
                        ContainerResponseContext responseContext) throws IOException {
        String method = requestContext.getMethod();
        String uri = requestContext.getUriInfo().getRequestUri().toString();
        int status = responseContext.getStatus();
        LOGGER.log(Level.INFO, "<-- Outgoing Response: {0} {1} -> Status {2}",
                new Object[]{method, uri, status});
    }
}
