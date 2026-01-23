package com.mh.documentplatform.adapter.validator;

import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.domain.validator.ComponentValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ParagraphValidator implements ComponentValidator {

    @Override
    public List<ValidationError> validate(Map<String, Object> component, String path) {
        List<ValidationError> errors = new ArrayList<>();
        if (!component.containsKey("text")) errors.add(new ValidationError(path, "Paragraph missing 'text'"));
        if (component.containsKey("children")) errors.add(new ValidationError(path, "Paragraph cannot have children"));
        return errors;
    }
}
