package com.mh.documentplatform.core.validation.schema;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mh.documentplatform.core.validation.ValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class JsonSchemaDataValidatorTest {

    private JsonSchemaDataValidator validator;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        validator = new JsonSchemaDataValidator();
        objectMapper = new ObjectMapper();
    }

    @Test
    void validateValidProductDatasheet() throws Exception {
        // Example Draft-07 schema for product datasheet
        String schemaJson = """
                {
                  "$schema": "http://json-schema.org/draft-07/schema#",
                  "type": "object",
                  "properties": {
                    "id": { "type": "string" },
                    "name": { "type": "string" },
                    "price": { "type": "number" }
                  },
                  "required": ["id", "name"]
                }
                """;

        String dataJson = """
                {
                  "id": "prod-001",
                  "name": "Product One",
                  "price": 9.99
                }
                """;

        JsonNode schemaNode = objectMapper.readTree(schemaJson);
        JsonNode dataNode = objectMapper.readTree(dataJson);

        ValidationResult result = validator.validate(schemaNode, dataNode);

        assertTrue(result.isValid(), "The data should pass validation");
    }

    @Test
    void validateInvalidProductDatasheet() throws Exception {
        String schemaJson = """
                {
                  "$schema": "http://json-schema.org/draft-07/schema#",
                  "type": "object",
                  "properties": {
                    "id": { "type": "string" },
                    "name": { "type": "string" },
                    "price": { "type": "number" }
                  },
                  "required": ["id", "name"]
                }
                """;

        String dataJson = """
                {
                  "id": "prod-002",
                  "price": 5.00
                }
                """;

        JsonNode schemaNode = objectMapper.readTree(schemaJson);
        JsonNode dataNode = objectMapper.readTree(dataJson);

        ValidationResult result = validator.validate(schemaNode, dataNode);

        assertFalse(result.isValid(), "The data should fail validation");
        assertEquals(1, result.getErrors().size(), "There should be 1 validation error");
        assertTrue(result.getErrors().get(0).message().contains("name"), "Error should mention missing 'name'");
    }
}
