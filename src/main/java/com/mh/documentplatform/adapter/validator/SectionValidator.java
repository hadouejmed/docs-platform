package com.mh.documentplatform.adapter.validator;

import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.core.validation.exception.TemplateValidationException;
import com.mh.documentplatform.domain.validator.ComponentValidator;
import com.mh.documentplatform.domain.validator.TemplateValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Validates "section" components.
 */
public class SectionValidator implements ComponentValidator {

    private final TemplateValidator templateValidator;

    public SectionValidator(TemplateValidator templateValidator) {
        this.templateValidator = templateValidator;
    }

    @Override
    public List<ValidationError> validate(Map<String, Object> component, String path) {
        if (component == null) {
            throw new TemplateValidationException(path + " cannot be null");
        }

        List<ValidationError> errors = new ArrayList<>();

        Object title = component.get("title");
        if (!(title instanceof String) || ((String) title).isBlank()) {
            errors.add(new ValidationError(path, "Section missing 'title'"));
        }

        Object childrenObj = component.getOrDefault("children", List.of());
        if (!(childrenObj instanceof List<?> childrenList)) {
            throw new TemplateValidationException(path + ".children must be a list");
        } else {
            for (int i = 0; i < childrenList.size(); i++) {
                Object childObj = childrenList.get(i);
                if (!(childObj instanceof Map<?, ?> childMap)) {
                    errors.add(new ValidationError(path + ".children[" + i + "]", "Child must be an object"));
                    continue;
                }

                @SuppressWarnings("unchecked")
                Map<String, Object> child = (Map<String, Object>) childMap;

                // Use TemplateValidator to recursively validate child
                errors.addAll(templateValidator.validateChild(child, path + ".children[" + i + "]"));
            }
        }

        return errors;
    }
}
