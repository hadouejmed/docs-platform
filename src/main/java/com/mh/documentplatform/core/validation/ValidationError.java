package com.mh.documentplatform.core.validation;

public record ValidationError(
    String path,
    String message
) {}
