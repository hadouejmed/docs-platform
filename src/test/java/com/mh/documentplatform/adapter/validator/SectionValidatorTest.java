package com.mh.documentplatform.adapter.validator;

import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.domain.validator.TemplateValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SectionValidatorTest {

    private SectionValidator sectionValidator;
    private TemplateValidator templateValidator;

    @BeforeEach
    void setUp() {
        // Minimal TemplateValidator with only ParagraphValidator for testing nested children
        var paragraphValidator = new ParagraphValidator();
        templateValidator = new TemplateValidator(Map.of("paragraph", paragraphValidator));
        sectionValidator = new SectionValidator(templateValidator);
    }

    @Test
    void validSection() {
        Map<String, Object> section = Map.of(
                "type", "section",
                "title", "Section 1",
                "children", List.of(
                        Map.of("type", "paragraph", "text", "Child paragraph")
                )
        );

        List<ValidationError> errors = sectionValidator.validate(section, "section");
        assertThat(errors).isEmpty();
    }

    @Test
    void missingTitle() {
        Map<String, Object> section = Map.of(
                "type", "section",
                "children", List.of()
        );

        List<ValidationError> errors = sectionValidator.validate(section, "section");
        assertThat(errors).extracting(ValidationError::message)
                .contains("Section missing 'title'");
    }

    @Test
    void childrenNotList() {
        Map<String, Object> section = Map.of(
                "type", "section",
                "title", "Title",
                "children", "wrong"
        );

        List<ValidationError> errors = sectionValidator.validate(section, "section");
        assertThat(errors).extracting(ValidationError::message)
                .contains("'children' must be array");
    }

    @Test
    void nestedChildValidationError() {
        Map<String, Object> section = Map.of(
                "type", "section",
                "title", "Title",
                "children", List.of(
                        Map.of("type", "paragraph") // missing text
                )
        );

        List<ValidationError> errors = sectionValidator.validate(section, "section");
        assertThat(errors).extracting(ValidationError::message)
                .contains("Paragraph missing 'text'");
    }
}
