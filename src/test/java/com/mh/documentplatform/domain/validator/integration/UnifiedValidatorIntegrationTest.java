package com.mh.documentplatform.domain.validator.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mh.documentplatform.adapter.validator.HeaderValidator;
import com.mh.documentplatform.adapter.validator.ParagraphValidator;
import com.mh.documentplatform.adapter.validator.SectionValidator;
import com.mh.documentplatform.adapter.validator.TableValidator;
import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.core.validation.ValidationResult;
import com.mh.documentplatform.core.validation.schema.JsonSchemaDataValidator;
import com.mh.documentplatform.domain.validator.TemplateValidator;
import com.mh.documentplatform.domain.validator.UnifiedValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class UnifiedValidatorIntegrationTest {

    private UnifiedValidator unifiedValidator;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() throws Exception {
        objectMapper = new ObjectMapper();

        // 1️⃣ Component-level validators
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

        // 2️⃣ JsonSchemaDataValidator
        JsonSchemaDataValidator jsonSchemaValidator = new JsonSchemaDataValidator();

        // 3️⃣ Draft-7 schema for product datasheet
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

        // 4️⃣ Unified validator
        unifiedValidator = new UnifiedValidator(jsonSchemaValidator, templateValidator, schemaNode);
    }

    @Test
    void validTemplate() throws Exception {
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
    }

    @Test
    void invalidTemplateBothSchemaAndComponent() throws Exception {
        String json = """
                {
                  "type": "wrong",
                  "children": [
                    { "type": "header", "text": "Title", "level": 10 },
                    { "type": "paragraph" },
                    { "type": "unknownComponent" }
                  ]
                }
                """;

        JsonNode templateNode = objectMapper.readTree(json);
        ValidationResult result = unifiedValidator.validate(templateNode);

        assertThat(result.isValid()).isFalse();
        List<ValidationError> errors = result.getErrors();

        // Schema error: type must be "document"
        assertThat(errors).anyMatch(e -> e.message().contains("Root object must be of type 'document'")
                || e.message().contains("must be 'document'"));

        // Component errors
        assertThat(errors).anyMatch(e -> e.message().contains("'level' must be 1-6"));
        assertThat(errors).anyMatch(e -> e.message().contains("Paragraph missing 'text'"));
        assertThat(errors).anyMatch(e -> e.message().contains("Unknown component type: unknownComponent"));
    }
}
