package com.mlops.api.exception;

// Simple exception for "I looked for that workspace/model ID and it's not
// in the DataStore". Used in a few different places, so it made more sense
// to have one shared exception rather than separate ones for every resource.
// This gets caught by ResourceNotFoundExceptionMapper and turned into a 404.
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
