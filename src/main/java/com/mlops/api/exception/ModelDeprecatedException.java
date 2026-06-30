package com.mlops.api.exception;

// We throw this when someone tries to POST a new evaluation metric to a
// model whose status is "DEPRECATED" - basically the model has been retired
// and shouldn't be monitored anymore.
// This gets caught by ModelDeprecatedExceptionMapper and turned into a 403.
public class ModelDeprecatedException extends RuntimeException {

    public ModelDeprecatedException(String message) {
        super(message);
    }
}
