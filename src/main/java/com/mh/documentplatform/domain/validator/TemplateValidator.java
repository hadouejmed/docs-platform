package com.mh.documentplatform.domain.validator;

import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.core.validation.exception.TemplateValidationException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TemplateValidator {

    private final Map<String, ComponentValidator> validators;

    public TemplateValidator(Map<String, ComponentValidator> validators) {
        this.validators = validators;
    }

    public List<ValidationError> validate(Map<String, Object> template) {
        if (template == null) {
            throw new TemplateValidationException("Template cannot be null");
        }

        Object typeObj = template.get("type");
        if (!"document".equals(typeObj)) {
            throw new TemplateValidationException("Root object must be of type 'document'");
        }

        Object childrenObj = template.get("children");
        if (!(childrenObj instanceof List<?> childrenList)) {
            throw new TemplateValidationException("Root 'children' must be an array");
        }

        List<ValidationError> errors = new ArrayList<>();

        for (int i = 0; i < childrenList.size(); i++) {
            Object childObj = childrenList.get(i);
            if (!(childObj instanceof Map<?, ?> childMap)) {
                errors.add(new ValidationError("document.children[" + i + "]", "Child must be an object"));
                continue;
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> child = (Map<String, Object>) childMap;

            try {
                validateComponent(child, "document.children[" + i + "]", errors);
            } catch (TemplateValidationException e) {
                // Convert structural exception in child to a ValidationError
                errors.add(new ValidationError("document.children[" + i + "]", e.getMessage()));
            }
        }

        return errors;
    }

    public List<ValidationError> validateChild(Map<String, Object> component, String path) {
        List<ValidationError> errors = new ArrayList<>();
        validateComponent(component, path, errors);
        return errors;
    }

    private void validateComponent(Map<String, Object> component, String path, List<ValidationError> errors) {
        Object typeObj = component.get("type");
        if (typeObj == null) {
            errors.add(new ValidationError(path, "Missing required field 'type'"));
            return;
        }

        String type = typeObj.toString();
        ComponentValidator validator = validators.get(type);
        if (validator == null) {
            errors.add(new ValidationError(path, "Unknown component type: " + type));
            return;
        }

        try {
            errors.addAll(validator.validate(component, path));
        } catch (TemplateValidationException e) {
            // Convert structural exceptions from component validators to a ValidationError
            errors.add(new ValidationError(path, e.getMessage()));
        }
    }
}
