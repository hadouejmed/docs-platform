package com.mh.documentplatform.core.validation.exception;

public class SchemaValidationException extends ValidationException {
    public SchemaValidationException(String message) {
        super(message);
    }

    public SchemaValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
