package com.mh.documentplatform.domain.validator.integration;

import com.mh.documentplatform.adapter.validator.HeaderValidator;
import com.mh.documentplatform.adapter.validator.ParagraphValidator;
import com.mh.documentplatform.adapter.validator.SectionValidator;
import com.mh.documentplatform.adapter.validator.TableValidator;
import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.core.validation.exception.TemplateValidationException;
import com.mh.documentplatform.domain.validator.ComponentValidator;
import com.mh.documentplatform.domain.validator.TemplateValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class TemplateValidatorIntegrationTest {

    private TemplateValidator templateValidator;

    @BeforeEach
    void setUp() {
        // Create a mutable map first
        Map<String, ComponentValidator> validatorsMap = new HashMap<>();

        // Step 1: Create TemplateValidator with empty map
        TemplateValidator shellValidator = new TemplateValidator(validatorsMap);

        // Step 2: Create SectionValidator referencing shell
        SectionValidator sectionValidator = new SectionValidator(shellValidator);

        // Step 3: Put all validators into the mutable map
        validatorsMap.put("header", new HeaderValidator());
        validatorsMap.put("paragraph", new ParagraphValidator());
        validatorsMap.put("table", new TableValidator());
        validatorsMap.put("section", sectionValidator);

        // Step 4: Assign TemplateValidator
        templateValidator = shellValidator;
    }


    @Test
    void validTemplate_noErrors() {
        Map<String, Object> template = Map.of(
                "type", "document",
                "children", List.of(
                        Map.of("type", "header", "text", "Title"),
                        Map.of("type", "section", "title", "S1", "children",
                                List.of(Map.of("type", "paragraph", "text", "Hello")))
                )
        );

        List<ValidationError> errors = templateValidator.validate(template);
        assertThat(errors).isEmpty();
    }

    @Test
    void templateWithErrors_returnsAllErrors() {
        Map<String, Object> template = Map.of(
                "type", "document",
                "children", List.of(
                        Map.of("type", "header"),               // missing text
                        Map.of("type", "paragraph", "text", "") // blank text
                )
        );

        List<ValidationError> errors = templateValidator.validate(template);
        assertThat(errors).hasSize(2)
                .extracting(ValidationError::message)
                .containsExactlyInAnyOrder("Header missing 'text'", "Paragraph missing 'text'");
    }

    @Test
    void rootNotDocument_throwsException() {
        Map<String, Object> template = Map.of(
                "type", "wrong"
        );
        assertThatThrownBy(() -> templateValidator.validate(template))
                .isInstanceOf(TemplateValidationException.class)
                .hasMessageContaining("Root object must be of type 'document'");
    }
}
