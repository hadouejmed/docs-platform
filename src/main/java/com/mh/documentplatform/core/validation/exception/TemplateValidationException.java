package com.mh.documentplatform.core.validation.exception;

public class TemplateValidationException extends ValidationException {
    public TemplateValidationException(String message) {
        super(message);
    }

    public TemplateValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
