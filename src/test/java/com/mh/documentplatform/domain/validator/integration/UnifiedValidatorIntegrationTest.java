package com.mh.documentplatform.domain.validator.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mh.documentplatform.adapter.validator.HeaderValidator;
import com.mh.documentplatform.adapter.validator.ParagraphValidator;
import com.mh.documentplatform.adapter.validator.SectionValidator;
import com.mh.documentplatform.adapter.validator.TableValidator;
import com.mh.documentplatform.core.validation.ValidationResult;
import com.mh.documentplatform.core.validation.exception.TemplateValidationException;
import com.mh.documentplatform.core.validation.schema.JsonSchemaDataValidator;
import com.mh.documentplatform.domain.validator.ComponentValidator;
import com.mh.documentplatform.domain.validator.TemplateValidator;
import com.mh.documentplatform.domain.validator.UnifiedValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UnifiedValidatorUnitTest {

    private UnifiedValidator unifiedValidator;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() throws Exception {
        objectMapper = new ObjectMapper();

        Map<String, ComponentValidator> validatorsMap = new HashMap<>();
        TemplateValidator templateValidator = new TemplateValidator(validatorsMap);
        SectionValidator sectionValidator = new SectionValidator(templateValidator);

        validatorsMap.put("header", new HeaderValidator());
        validatorsMap.put("paragraph", new ParagraphValidator());
        validatorsMap.put("table", new TableValidator());
        validatorsMap.put("section", sectionValidator);

        JsonSchemaDataValidator jsonSchemaValidator = new JsonSchemaDataValidator();

        String schemaJson = """
                {
                  "$schema": "http://json-schema.org/draft-07/schema#",
                  "type": "object",
                  "properties": {
                    "type": { "type": "string", "enum": ["document"] },
                    "children": { "type": "array" }
                  },
                  "required": ["type", "children"]
                }
                """;

        JsonNode schemaNode = objectMapper.readTree(schemaJson);

        unifiedValidator = new UnifiedValidator(jsonSchemaValidator, templateValidator, schemaNode);
    }

    @Test
    void validTemplate_noErrors() throws Exception {
        String json = """
                {
                  "type": "document",
                  "children": [
                    { "type": "header", "text": "Title", "level": 1 },
                    { "type": "paragraph", "text": "Para" },
                    {
                      "type": "section",
                      "title": "S1",
                      "children": [
                        { "type": "paragraph", "text": "Nested" }
                      ]
                    }
                  ]
                }
                """;

        ValidationResult result = unifiedValidator.validate(objectMapper.readTree(json));
        assertThat(result.isValid()).isTrue();
        assertThat(result.getErrors()).isEmpty();
    }

    @Test
    void missingTypeAndChildren_returnsErrors() throws Exception {
        String json = "{}";
        ValidationResult result = unifiedValidator.validate(objectMapper.readTree(json));

        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).anyMatch(e -> e.message().contains("Root object must be of type 'document'"));
    }

    @Test
    void unknownComponent_returnsError() throws Exception {
        String json = """
                {
                  "type": "document",
                  "children": [
                    { "type": "unknown" }
                  ]
                }
                """;

        ValidationResult result = unifiedValidator.validate(objectMapper.readTree(json));
        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).anyMatch(e -> e.message().contains("Unknown component type"));
    }

    @Test
    void nestedSections_validateAllChildren() throws Exception {
        String json = """
                {
                  "type": "document",
                  "children": [
                    {
                      "type": "section",
                      "title": "S1",
                      "children": [
                        { "type": "paragraph" },
                        { "type": "header", "text": "H1", "level": 2 }
                      ]
                    }
                  ]
                }
                """;

        ValidationResult result = unifiedValidator.validate(objectMapper.readTree(json));

        assertThat(result.isValid()).isFalse();
        // Paragraph missing text
        assertThat(result.getErrors()).anyMatch(e -> e.message().contains("Paragraph missing 'text'"));
        // Header ok
        assertThat(result.getErrors()).noneMatch(e -> e.message().contains("Header missing 'text'"));
    }

    @Test
    void nullInput_throwsTemplateValidationException() {
        assertThrows(TemplateValidationException.class, () -> unifiedValidator.validate(null));
    }

    @Test
    void invalidJsonStructure_returnsSchemaErrors() throws Exception {
        String json = """
                { "type": 123, "children": "notArray" }
                """;

        ValidationResult result = unifiedValidator.validate(objectMapper.readTree(json));

        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).anyMatch(e -> e.message().contains("must be 'document'"));
    }
}
