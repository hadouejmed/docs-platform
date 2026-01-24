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

        // JsonSchema validator (Draft 2020-12)
        JsonSchemaDataValidator jsonSchemaValidator = new JsonSchemaDataValidator();

        // Modern Draft 2020-12 schema (nested properties)
        String schemaJson = """
                {
                  "$schema": "https://json-schema.org/draft/2020-12/schema",
                  "type": "object",
                  "properties": {
                    "type": { "type": "string", "enum": ["document"] },
                    "children": {
                      "type": "array",
                      "items": {
                        "type": "object",
                        "properties": {
                          "type": { "type": "string" },
                          "title": { "type": "string" },
                          "text": { "type": "string" },
                          "level": { "type": "integer" }
                        },
                        "required": ["type"]
                      }
                    }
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
                    { "type": "paragraph", "text": "Intro paragraph" },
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
    void missingTypeInChild_returnsComponentError() throws Exception {
        String json = """
                {
                  "type": "document",
                  "children": [
                    { "text": "Missing type field" }
                  ]
                }
                """;

        JsonNode templateNode = objectMapper.readTree(json);
        ValidationResult result = unifiedValidator.validate(templateNode);

        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors())
                .anyMatch(e -> e.path().contains("document.children[0]") && e.message().contains("Missing required field 'type'"));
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
        assertThat(result.getErrors())
                .anyMatch(e -> e.message().contains("Unknown component type"));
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
        assertThat(result.getErrors())
                .anyMatch(e -> e.path().contains("document.children[0].children[0]") && e.message().contains("Paragraph"));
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
        assertThat(result.getErrors())
                .anyMatch(e -> e.message().contains("must be of type 'document'"));
    }
}
