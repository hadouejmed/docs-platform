package com.mh.documentplatform.adapter.validator;

import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.core.validation.exception.TemplateValidationException;
import com.mh.documentplatform.domain.validator.ComponentValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Validates "header" components.
 */
public class HeaderValidator implements ComponentValidator {

    @Override
    public List<ValidationError> validate(Map<String, Object> component, String path) {
        if (component == null) {
            throw new TemplateValidationException(path + " cannot be null");
        }

        List<ValidationError> errors = new ArrayList<>();

        Object text = component.get("text");
        if (!(text instanceof String) || ((String) text).isBlank()) {
            errors.add(new ValidationError(path, "Header missing 'text'"));
        }

        Object levelObj = component.getOrDefault("level", 1);
        if (!(levelObj instanceof Number)) {
            errors.add(new ValidationError(path, "'level' must be a number between 1 and 6"));
        } else {
            int level = ((Number) levelObj).intValue();
            if (level < 1 || level > 6) {
                errors.add(new ValidationError(path, "'level' must be between 1 and 6"));
            }
        }

        return errors;
    }
}
