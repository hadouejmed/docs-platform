package com.mh.documentplatform.adapter.validator;

import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.core.validation.exception.TemplateValidationException;
import com.mh.documentplatform.domain.validator.ComponentValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Validates "paragraph" components.
 */
public class ParagraphValidator implements ComponentValidator {

    @Override
    public List<ValidationError> validate(Map<String, Object> component, String path) {
        if (component == null) {
            throw new TemplateValidationException(path + " cannot be null");
        }

        List<ValidationError> errors = new ArrayList<>();

        Object text = component.get("text");
        if (!(text instanceof String) || ((String) text).isBlank()) {
            errors.add(new ValidationError(path, "Paragraph missing 'text'"));
        }

        return errors;
    }
}
