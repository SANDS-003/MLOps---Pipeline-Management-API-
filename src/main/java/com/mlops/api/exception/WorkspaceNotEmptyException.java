package com.mlops.api.exception;

// We throw this when someone tries to DELETE a workspace that still has
// models inside it. We don't want "orphaned" models pointing at a workspace
// that no longer exists, so we block the delete.
// This gets caught by WorkspaceNotEmptyExceptionMapper and turned into a 409.
public class WorkspaceNotEmptyException extends RuntimeException {

    public WorkspaceNotEmptyException(String message) {
        super(message);
    }
}
