package com.mlops.api.exception;

// We throw this when someone tries to create a new Model but gives a
// workspaceId that doesn't actually exist in our DataStore.
// This gets caught by LinkedWorkspaceNotFoundExceptionMapper and turned into a 422.
public class LinkedWorkspaceNotFoundException extends RuntimeException {

    public LinkedWorkspaceNotFoundException(String message) {
        super(message);
    }
}
