package com.mh.documentplatform.domain.validator.unit;

import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.domain.validator.ComponentValidator;
import com.mh.documentplatform.domain.validator.TemplateValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class TemplateValidatorUnitTest {

    private TemplateValidator templateValidator;

    @BeforeEach
    void setUp() {
        // Minimal dummy validators
        ComponentValidator dummyValidator = (component, path) -> List.of();
        templateValidator = new TemplateValidator(
                Map.of(
                        "header", dummyValidator,
                        "paragraph", dummyValidator,
                        "section", new TemplateValidator(Map.of())::validateChild // dummy section validator
                )
        );
    }

    @Test
    void validTemplate_noErrors() {
        Map<String, Object> template = Map.of(
                "type", "document",
                "children", List.of(
                        Map.of("type", "header"),
                        Map.of("type", "paragraph")
                )
        );

        List<ValidationError> errors = templateValidator.validate(template);
        assertThat(errors).isEmpty();
    }

    @Test
    void nullTemplate_returnsError() {
        List<ValidationError> errors = templateValidator.validate(null);
        assertThat(errors)
                .anyMatch(e -> e.path().equals("document") && e.message().contains("Template cannot be null"));
    }

    @Test
    void rootTypeNotDocument_returnsError() {
        Map<String, Object> template = Map.of(
                "type", "wrong",
                "children", List.of()
        );

        List<ValidationError> errors = templateValidator.validate(template);
        assertThat(errors)
                .anyMatch(e -> e.path().equals("document") && e.message().contains("Root object must be of type 'document'"));
    }

    @Test
    void missingTypeField_returnsError() {
        Map<String, Object> template = Map.of(
                "type", "document",
                "children", List.of(
                        Map.of("text", "Missing type")
                )
        );

        List<ValidationError> errors = templateValidator.validate(template);
        assertThat(errors)
                .anyMatch(e -> e.message().contains("Missing required field 'type'"));
    }

    @Test
    void unknownComponent_returnsError() {
        Map<String, Object> template = Map.of(
                "type", "document",
                "children", List.of(
                        Map.of("type", "unknown")
                )
        );

        List<ValidationError> errors = templateValidator.validate(template);
        assertThat(errors)
                .anyMatch(e -> e.message().contains("Unknown component type"));
    }
}
