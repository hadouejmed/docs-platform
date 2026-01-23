package com.mh.documentplatform.adapter.validator;

import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.core.validation.exception.TemplateValidationException;
import com.mh.documentplatform.domain.validator.TemplateValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class SectionValidatorTest {

    private TemplateValidator templateValidator;
    private SectionValidator validator;

    @BeforeEach
    void setUp() {
        templateValidator = new TemplateValidator(Map.of(
                "header", new HeaderValidator(),
                "paragraph", new ParagraphValidator(),
                "table", new TableValidator()
        ));
        validator = new SectionValidator(templateValidator);
    }

    @Test
    void validSection_noErrors() {
        Map<String, Object> section = Map.of(
                "type", "section",
                "title", "Section 1",
                "children", List.of(Map.of("type", "paragraph", "text", "Hello"))
        );
        List<ValidationError> errors = validator.validate(section, "$.section");
        assertThat(errors).isEmpty();
    }

    @Test
    void missingTitle_returnsError() {
        Map<String, Object> section = Map.of(
                "type", "section",
                "children", List.of()
        );
        List<ValidationError> errors = validator.validate(section, "$.section");
        assertThat(errors).hasSize(1)
                .first()
                .extracting(ValidationError::message)
                .isEqualTo("Section missing 'title'");
    }

    @Test
    void childrenNotList_throwsException() {
        Map<String, Object> section = Map.of(
                "type", "section",
                "title", "S1",
                "children", "notalist"
        );
        assertThatThrownBy(() -> validator.validate(section, "$.section"))
                .isInstanceOf(TemplateValidationException.class)
                .hasMessageContaining("$.section.children must be a list");
    }
}
