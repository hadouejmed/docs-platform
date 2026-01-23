package com.mh.documentplatform.adapter.validator;

import com.mh.documentplatform.core.validation.ValidationError;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ParagraphValidatorTest {

    private final ParagraphValidator validator = new ParagraphValidator();

    @Test
    void validParagraph() {
        Map<String, Object> paragraph = Map.of(
                "type", "paragraph",
                "text", "This is a paragraph."
        );

        List<ValidationError> errors = validator.validate(paragraph, "paragraph");
        assertThat(errors).isEmpty();
    }

    @Test
    void missingText() {
        Map<String, Object> paragraph = Map.of("type", "paragraph");
        List<ValidationError> errors = validator.validate(paragraph, "paragraph");
        assertThat(errors).extracting(ValidationError::message)
                .contains("Paragraph missing 'text'");
    }

    @Test
    void hasChildren() {
        Map<String, Object> paragraph = new HashMap<>();
        paragraph.put("type", "paragraph");
        paragraph.put("text", "text");
        paragraph.put("children", List.of());

        List<ValidationError> errors = validator.validate(paragraph, "paragraph");
        assertThat(errors).extracting(ValidationError::message)
                .contains("Paragraph cannot have children");
    }
}
