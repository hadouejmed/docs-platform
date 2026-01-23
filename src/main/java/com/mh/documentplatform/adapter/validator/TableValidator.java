package com.mh.documentplatform.adapter.validator;

import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.core.validation.exception.TemplateValidationException;
import com.mh.documentplatform.domain.validator.ComponentValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Validates "table" components.
 */
public class TableValidator implements ComponentValidator {

    @Override
    public List<ValidationError> validate(Map<String, Object> component, String path) {
        if (component == null) {
            throw new TemplateValidationException(path + " cannot be null");
        }

        List<ValidationError> errors = new ArrayList<>();

        Object columnsObj = component.get("columns");
        Object rowsObj = component.get("rows");

        if (!(columnsObj instanceof List<?> columns)) {
            throw new TemplateValidationException(path + ".columns must be a list");
        }

        if (!(rowsObj instanceof List<?> rows)) {
            throw new TemplateValidationException(path + ".rows must be a list");
        }

        int colCount = columns.size();
        for (int i = 0; i < rows.size(); i++) {
            Object rowObj = rows.get(i);
            if (!(rowObj instanceof List<?> row)) {
                errors.add(new ValidationError(path + ".rows[" + i + "]", "Row must be a list"));
                continue;
            }
            if (row.size() != colCount) {
                errors.add(new ValidationError(path + ".rows[" + i + "]", "Row length does not match columns count"));
            }
        }

        return errors;
    }
}
