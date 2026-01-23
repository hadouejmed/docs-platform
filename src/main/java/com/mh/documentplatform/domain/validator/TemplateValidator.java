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

    /**
     * Validate a template represented as a Map.
     * All validation errors are returned in the list.
     *
     * @param template the template map
     * @return list of validation errors (empty if valid)
     */
    public List<ValidationError> validate(Map<String, Object> template) {
        List<ValidationError> errors = new ArrayList<>();
        if (template == null) {
            errors.add(new ValidationError("document", "Template cannot be null"));
            return errors;
        }

        Object typeObj = template.get("type");
        if (!"document".equals(typeObj)) {
            errors.add(new ValidationError("document", "Root object must be of type 'document'"));
            return errors;
        }

        Object childrenObj = template.get("children");
        if (!(childrenObj instanceof List<?> childrenList)) {
            errors.add(new ValidationError("document", "Root 'children' must be an array"));
            return errors;
        }

        for (int i = 0; i < childrenList.size(); i++) {
            Object childObj = childrenList.get(i);
            if (!(childObj instanceof Map<?, ?> childMap)) {
                errors.add(new ValidationError("document.children[" + i + "]", "Child must be an object"));
                continue;
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> child = (Map<String, Object>) childMap;
            validateComponent(child, "document.children[" + i + "]", errors);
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
