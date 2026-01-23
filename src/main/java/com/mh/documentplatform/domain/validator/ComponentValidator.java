package com.mh.documentplatform.domain.validator;

import com.mh.documentplatform.core.validation.ValidationError;

import java.util.List;
import java.util.Map;

public interface ComponentValidator {
    List<ValidationError> validate(Map<String, Object> component, String path);
}
