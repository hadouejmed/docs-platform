package com.mh.documentplatform.domain.validator;

import com.fasterxml.jackson.databind.JsonNode;
import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.core.validation.ValidationResult;
import com.mh.documentplatform.core.validation.schema.JsonSchemaDataValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Unified validator that validates:
 * 1. JSON structure against schema (Draft-7)
 * 2. Component DSL rules
 * Returns merged ValidationResult
 */
public class UnifiedValidator {

    private final JsonSchemaDataValidator jsonSchemaValidator;
    private final TemplateValidator templateValidator;
    private final JsonNode schemaNode;

    /**
     * @param jsonSchemaValidator JSON Schema validator
     * @param templateValidator   Component-level DSL validator
     * @param schemaNode          Draft-7 JSON Schema as JsonNode
     */
    public UnifiedValidator(JsonSchemaDataValidator jsonSchemaValidator,
                            TemplateValidator templateValidator,
                            JsonNode schemaNode) {
        this.jsonSchemaValidator = jsonSchemaValidator;
        this.templateValidator = templateValidator;
        this.schemaNode = schemaNode;
    }

    /**
     * Validates the template against both schema and DSL rules
     *
     * @param templateNode JSON template as JsonNode
     * @return merged ValidationResult
     */
    public ValidationResult validate(JsonNode templateNode) {
        List<ValidationError> allErrors = new ArrayList<>();

        // 1️⃣ Schema validation
        ValidationResult schemaResult = jsonSchemaValidator.validate(schemaNode, templateNode);
        if (!schemaResult.isValid()) {
            allErrors.addAll(schemaResult.getErrors());
        }

        // 2️⃣ Component-level DSL validation
        // Convert JsonNode to Map for TemplateValidator
        Map<String, Object> templateMap = MapConverter.toMap(templateNode);
        List<ValidationError> componentErrors = templateValidator.validate(templateMap);
        allErrors.addAll(componentErrors);

        // 3️⃣ Merge results
        if (allErrors.isEmpty()) {
            return ValidationResult.ok();
        } else {
            return ValidationResult.failed(allErrors);
        }
    }
}
