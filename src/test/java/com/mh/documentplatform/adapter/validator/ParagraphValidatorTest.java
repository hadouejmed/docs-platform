package com.mh.documentplatform.adapter.validator;

import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.core.validation.exception.TemplateValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class ParagraphValidatorTest {

    private final ParagraphValidator validator = new ParagraphValidator();

    @Test
    void validParagraph_noErrors() {
        Map<String, Object> para = Map.of("type", "paragraph", "text", "Some text");
        List<ValidationError> errors = validator.validate(para, "$.para");
        assertThat(errors).isEmpty();
    }

    @Test
    void missingText_returnsError() {
        Map<String, Object> para = Map.of("type", "paragraph");
        List<ValidationError> errors = validator.validate(para, "$.para");
        assertThat(errors).hasSize(1)
                .first()
                .extracting(ValidationError::message)
                .isEqualTo("Paragraph missing 'text'");
    }

    @Test
    void nullComponent_throwsException() {
        assertThatThrownBy(() -> validator.validate(null, "$.para"))
                .isInstanceOf(TemplateValidationException.class);
    }
}
