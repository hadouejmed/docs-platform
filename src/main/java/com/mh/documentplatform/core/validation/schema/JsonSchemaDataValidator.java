package com.mh.documentplatform.core.validation.schema;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.core.validation.ValidationResult;
import com.networknt.schema.Error;
import com.networknt.schema.InputFormat;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;

import java.util.List;

public class JsonSchemaDataValidator {

    private final SchemaRegistry schemaRegistry =
            SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_7);

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Validates dataNode against schemaNode.
     *
     * @param schemaNode JSON Schema as a JsonNode
     * @param dataNode   Data to validate as a JsonNode
     * @return ValidationResult with errors if invalid
     */
    public ValidationResult validate(JsonNode schemaNode, JsonNode dataNode) {
        try {
            // Convert schema to String (networknt API requires String content)
            String schemaContent = objectMapper.writeValueAsString(schemaNode);

            // Load schema
            Schema schema = schemaRegistry.getSchema(schemaContent);

            // Detect ref-resolution issues early
            schema.initializeValidators();

            // Validate data
            List<Error> errors = schema.validate(
                    dataNode.toString(),
                    InputFormat.JSON
            );

            if (errors.isEmpty()) {
                return ValidationResult.ok();
            }

            List<ValidationError> validationErrors = errors.stream()
                    .map(error -> new ValidationError(
                            error.getInstanceLocation().toString(),
                            error.getMessage()
                    ))
                    .toList();

            return ValidationResult.failed(validationErrors);

        } catch (Exception e) {
            return ValidationResult.failed(List.of(
                    new ValidationError(
                            "/schema",
                            "Failed to load or parse schema: " + e.getMessage()
                    )
            ));
        }
    }
}
