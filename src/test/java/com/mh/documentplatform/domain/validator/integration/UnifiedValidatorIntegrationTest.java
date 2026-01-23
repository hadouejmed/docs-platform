package com.mh.documentplatform.domain.validator.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mh.documentplatform.adapter.validator.HeaderValidator;
import com.mh.documentplatform.adapter.validator.ParagraphValidator;
import com.mh.documentplatform.adapter.validator.SectionValidator;
import com.mh.documentplatform.adapter.validator.TableValidator;
import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.core.validation.ValidationResult;
import com.mh.documentplatform.core.validation.exception.TemplateValidationException;
import com.mh.documentplatform.core.validation.schema.JsonSchemaDataValidator;
import com.mh.documentplatform.domain.validator.TemplateValidator;
import com.mh.documentplatform.domain.validator.UnifiedValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UnifiedValidatorIntegrationTest {

    private UnifiedValidator unifiedValidator;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() throws Exception {
        objectMapper = new ObjectMapper();

        // Component validators
        var headerValidator = new HeaderValidator();
        var paragraphValidator = new ParagraphValidator();
        var tableValidator = new TableValidator();

        TemplateValidator baseValidator = new TemplateValidator(
                Map.of(
                        "header", headerValidator,
                        "paragraph", paragraphValidator,
                        "table", tableValidator
                )
        );

        var sectionValidator = new SectionValidator(baseValidator);

        TemplateValidator templateValidator = new TemplateValidator(
                Map.of(
                        "header", headerValidator,
                        "paragraph", paragraphValidator,
                        "table", tableValidator,
                        "section", sectionValidator
                )
        );

        // JSON Schema validator
        JsonSchemaDataValidator jsonSchemaValidator = new JsonSchemaDataValidator();

        // Draft-7 schema for root document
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

        // Unified validator
        unifiedValidator = new UnifiedValidator(jsonSchemaValidator, templateValidator, schemaNode);
    }

    @Test
    void validTemplate_returnsValid() throws Exception {
        String json = """
                {
                  "type": "document",
                  "children": [
                    { "type": "header", "text": "Title", "level": 1 },
                    { "type": "paragraph", "text": "Some paragraph" },
                    {
                      "type": "section",
                      "title": "Section 1",
                      "children": [
                        { "type": "paragraph", "text": "Nested paragraph" }
                      ]
                    }
                  ]
                }
                """;

        JsonNode templateNode = objectMapper.readTree(json);
        ValidationResult result = unifiedValidator.validate(templateNode);

        assertThat(result.isValid()).isTrue();
        assertThat(result.getErrors()).isEmpty();
    }

    @Test
    void nullTemplate_throwsException() {
        assertThatThrownBy(() -> unifiedValidator.validate(null))
                .isInstanceOf(TemplateValidationException.class)
                .hasMessageContaining("Template node cannot be null");
    }

    @Test
    void invalidRootType_returnsSchemaError() throws Exception {
        String json = """
                {
                  "type": "wrong",
                  "children": []
                }
                """;

        JsonNode templateNode = objectMapper.readTree(json);
        ValidationResult result = unifiedValidator.validate(templateNode);

        assertThat(result.isValid()).isFalse();

        // Schema-level error (root type)
        assertThat(result.getErrors())
                .anyMatch(e -> e.message().contains("must be of type 'document'"));
    }

    @Test
    void missingTypeAndChildren_returnsErrors() throws Exception {
        String json = "{}";
        JsonNode templateNode = objectMapper.readTree(json);

        ValidationResult result = unifiedValidator.validate(templateNode);

        assertThat(result.isValid()).isFalse();

        // Schema-level error
        List<ValidationError> errors = result.getErrors();
        assertThat(errors)
                .anyMatch(e -> e.path().equals("document") && e.message().contains("must be of type 'document'"));
    }

    @Test
    void unknownComponent_returnsError() throws Exception {
        String json = """
                {
                  "type": "document",
                  "children": [
                    { "type": "unknownComponent" }
                  ]
                }
                """;

        JsonNode templateNode = objectMapper.readTree(json);
        ValidationResult result = unifiedValidator.validate(templateNode);

        assertThat(result.isValid()).isFalse();

        // Component-level error
        assertThat(result.getErrors())
                .anyMatch(e -> e.message().contains("Unknown component type"));
    }

    @Test
    void invalidComponentStructure_returnsErrors() throws Exception {
        String json = """
                {
                  "type": "document",
                  "children": [
                    { "type": "paragraph" }
                  ]
                }
                """;

        JsonNode templateNode = objectMapper.readTree(json);
        ValidationResult result = unifiedValidator.validate(templateNode);

        assertThat(result.isValid()).isFalse();

        // Component-level error: paragraph missing text
        assertThat(result.getErrors())
                .anyMatch(e -> e.message().contains("Paragraph"));
    }

    @Test
    void nestedSectionWithInvalidComponent_returnsErrors() throws Exception {
        String json = """
                {
                  "type": "document",
                  "children": [
                    {
                      "type": "section",
                      "title": "Section",
                      "children": [
                        { "type": "paragraph" }
                      ]
                    }
                  ]
                }
                """;

        JsonNode templateNode = objectMapper.readTree(json);
        ValidationResult result = unifiedValidator.validate(templateNode);

        assertThat(result.isValid()).isFalse();

        // Component-level error path inside nested section
        assertThat(result.getErrors())
                .anyMatch(e -> e.path().contains("document.children[0].children[0]"));
    }
}
