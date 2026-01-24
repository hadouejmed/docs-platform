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
import java.util.stream.Collectors;

/**
 * JSON Schema validator using NetworkNT, Draft 2020-12.
 * Supports SchemaLocation and caching for $ref resolution.
 */
public class JsonSchemaDataValidator {

    private final SchemaRegistry schemaRegistry =
            SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12);

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Validate a JsonNode data against a schema node.
     *
     * @param schemaNode the JSON Schema
     * @param dataNode   the JSON data
     * @return ValidationResult with all errors
     */
    public ValidationResult validate(JsonNode schemaNode, JsonNode dataNode) {
        try {
            String schemaContent = objectMapper.writeValueAsString(schemaNode);

            // Use SchemaLocation for proper $ref handling
            Schema schema = schemaRegistry.getSchema(schemaContent);

            schema.initializeValidators(); // pre-load validators

            List<Error> errors = schema.validate(
                    dataNode.toString(),
                    InputFormat.JSON
            );

            if (errors.isEmpty()) {
                return ValidationResult.ok();
            }

            List<ValidationError> validationErrors = errors.stream()
                    .map(e -> new ValidationError(
                            e.getInstanceLocation().toString(),
                            e.getMessage()
                    ))
                    .collect(Collectors.toList());

            return ValidationResult.failed(validationErrors);

        } catch (Exception e) {
            return ValidationResult.failed(List.of(
                    new ValidationError("/schema", "Failed to load or parse schema: " + e.getMessage())
            ));
        }
    }
}
