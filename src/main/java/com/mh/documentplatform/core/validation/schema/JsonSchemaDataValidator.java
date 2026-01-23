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

    private final SchemaRegistry schemaRegistry = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_7);
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Validates dataNode against schemaNode.
     */
    public ValidationResult validate(JsonNode schemaNode, JsonNode dataNode) {
        try {
            String schemaContent = objectMapper.writeValueAsString(schemaNode);
            Schema schema = schemaRegistry.getSchema(schemaContent);
            schema.initializeValidators();

            List<Error> errors = schema.validate(dataNode.toString(), InputFormat.JSON);

            if (errors.isEmpty()) return ValidationResult.ok();

            List<ValidationError> validationErrors = errors.stream()
                    .map(err -> new ValidationError(err.getInstanceLocation().toString(), err.getMessage()))
                    .toList();

            return ValidationResult.failed(validationErrors);

        } catch (Exception e) {
            return ValidationResult.failed(List.of(
                    new ValidationError("/schema", "Failed to load or parse schema: " + e.getMessage())
            ));
        }
    }
}
