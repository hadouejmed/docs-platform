package com.mh.documentplatform.adapter.validator;

import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.domain.validator.ComponentValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class HeaderValidator implements ComponentValidator {

    @Override
    public List<ValidationError> validate(Map<String, Object> component, String path) {
        List<ValidationError> errors = new ArrayList<>();

        Object levelObj = component.get("level");
        if (levelObj == null) errors.add(new ValidationError(path, "Header missing 'level'"));
        else if (!(levelObj instanceof Integer)) errors.add(new ValidationError(path, "'level' must be integer"));
        else if ((Integer) levelObj < 1 || (Integer) levelObj > 6)
            errors.add(new ValidationError(path, "'level' must be 1-6"));

        if (!component.containsKey("text")) errors.add(new ValidationError(path, "Header missing 'text'"));
        if (component.containsKey("children")) errors.add(new ValidationError(path, "Header cannot have children"));

        return errors;
    }
}
