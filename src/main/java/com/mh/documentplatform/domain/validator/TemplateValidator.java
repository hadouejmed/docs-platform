package com.mh.documentplatform.domain.validator;

import com.mh.documentplatform.core.validation.ValidationError;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TemplateValidator {

    private final Map<String, ComponentValidator> validators;

    public TemplateValidator(Map<String, ComponentValidator> validators) {
        this.validators = validators;
    }

    public List<ValidationError> validate(Map<String, Object> template) {
        List<ValidationError> errors = new ArrayList<>();

        Object typeObj = template.get("type");
        if (typeObj == null || !"document".equals(typeObj.toString())) {
            errors.add(new ValidationError("document", "Root object must be of type 'document'"));
            return errors;
        }

        Object childrenObj = template.get("children");
        if (!(childrenObj instanceof List)) {
            errors.add(new ValidationError("document", "Root 'children' must be an array"));
            return errors;
        }

        List<Map<String, Object>> children = (List<Map<String, Object>>) childrenObj;
        for (int i = 0; i < children.size(); i++) {
            validateComponent(children.get(i), "document.children[" + i + "]", errors);
        }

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

        errors.addAll(validator.validate(component, path));
    }
}
