package com.mh.documentplatform.domain.validator;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.core.validation.ValidationResult;
import com.mh.documentplatform.core.validation.exception.TemplateValidationException;
import com.mh.documentplatform.core.validation.schema.JsonSchemaDataValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * UnifiedValidator combines:
 * 1️⃣ JSON Schema validation (Draft-7)
 * 2️⃣ Component-level DSL validation (TemplateValidator)
 * and merges all errors into a single ValidationResult.
 *
 * Exceptions are thrown only for unexpected system failures (e.g., parsing errors).
 */
public class UnifiedValidator {

    private final JsonSchemaDataValidator jsonSchemaValidator;
    private final TemplateValidator templateValidator;
    private final JsonNode schemaNode;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public UnifiedValidator(JsonSchemaDataValidator jsonSchemaValidator,
                            TemplateValidator templateValidator,
                            JsonNode schemaNode) {
        if (jsonSchemaValidator == null || templateValidator == null || schemaNode == null) {
            throw new TemplateValidationException("UnifiedValidator cannot be constructed with null arguments");
        }
        this.jsonSchemaValidator = jsonSchemaValidator;
        this.templateValidator = templateValidator;
        this.schemaNode = schemaNode;
    }

    /**
     * Validate a template JsonNode:
     * - First against JSON Schema
     * - Then against component validators
     * - Merge all errors
     *
     * @param templateNode the template to validate
     * @return ValidationResult containing all errors
     * @throws TemplateValidationException for unexpected system issues
     */
    public ValidationResult validate(JsonNode templateNode) {
        if (templateNode == null) {
            throw new TemplateValidationException("Template node cannot be null");
        }

        List<ValidationError> allErrors = new ArrayList<>();

        // 1️⃣ JSON Schema validation
        ValidationResult schemaResult = jsonSchemaValidator.validate(schemaNode, templateNode);
        if (!schemaResult.isValid()) {
            allErrors.addAll(schemaResult.getErrors());
        }

        // 2️⃣ Convert JsonNode to Map<String,Object> for TemplateValidator
        Map<String, Object> templateMap;
        try {
            templateMap = objectMapper.convertValue(templateNode, Map.class);
        } catch (IllegalArgumentException e) {
            throw new TemplateValidationException("Failed to convert JSON node to Map: " + e.getMessage(), e);
        }

        // 3️⃣ Component-level validation
        try {
            List<ValidationError> componentErrors = templateValidator.validate(templateMap);
            allErrors.addAll(componentErrors);
        } catch (Exception e) {
            throw new TemplateValidationException("Unexpected error during component validation", e);
        }

        // 4️⃣ Return merged result
        return allErrors.isEmpty() ? ValidationResult.ok() : ValidationResult.failed(allErrors);
    }
}
