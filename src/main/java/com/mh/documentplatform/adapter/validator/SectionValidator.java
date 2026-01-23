package com.mh.documentplatform.adapter.validator;

import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.domain.validator.ComponentValidator;
import com.mh.documentplatform.domain.validator.TemplateValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SectionValidator implements ComponentValidator {

    private final TemplateValidator templateValidator;

    public SectionValidator(TemplateValidator templateValidator) {
        this.templateValidator = templateValidator;
    }

    @Override
    public List<ValidationError> validate(Map<String, Object> component, String path) {
        List<ValidationError> errors = new ArrayList<>();
        if (!component.containsKey("title")) errors.add(new ValidationError(path, "Section missing 'title'"));

        Object childrenObj = component.get("children");
        if (!(childrenObj instanceof List)) errors.add(new ValidationError(path, "'children' must be array"));
        else {
            List<Map<String, Object>> children = (List<Map<String, Object>>) childrenObj;
            for (int i = 0; i < children.size(); i++) {
                errors.addAll(templateValidator.validate(children.get(i)));
            }
        }
        return errors;
    }
}
