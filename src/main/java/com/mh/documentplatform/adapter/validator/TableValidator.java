package com.mh.documentplatform.adapter.validator;

import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.domain.validator.ComponentValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TableValidator implements ComponentValidator {

    @Override
    public List<ValidationError> validate(Map<String, Object> component, String path) {
        List<ValidationError> errors = new ArrayList<>();

        Object columnsObj = component.get("columns");
        Object rowsObj = component.get("rows");

        if (!(columnsObj instanceof List) || ((List<?>) columnsObj).isEmpty())
            errors.add(new ValidationError(path, "'columns' must be non-empty array"));

        if (!(rowsObj instanceof List)) errors.add(new ValidationError(path, "'rows' must be array"));
        else if (columnsObj instanceof List) {
            int colCount = ((List<?>) columnsObj).size();
            List<?> rows = (List<?>) rowsObj;
            for (int i = 0; i < rows.size(); i++) {
                Object rowObj = rows.get(i);
                if (!(rowObj instanceof List)) errors.add(new ValidationError(path + ".rows[" + i + "]", "Row must be array"));
                else if (((List<?>) rowObj).size() != colCount)
                    errors.add(new ValidationError(path + ".rows[" + i + "]", "Row length must match columns"));
            }
        }

        if (component.containsKey("children")) errors.add(new ValidationError(path, "Table cannot have children"));

        return errors;
    }
}
