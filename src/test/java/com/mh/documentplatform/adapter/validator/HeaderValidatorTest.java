package com.mh.documentplatform.adapter.validator;

import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.core.validation.exception.TemplateValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class HeaderValidatorTest {

    private final HeaderValidator validator = new HeaderValidator();

    @Test
    void validHeader_noErrors() {
        Map<String, Object> header = Map.of(
                "type", "header",
                "text", "Title",
                "level", 2
        );
        List<ValidationError> errors = validator.validate(header, "$.header");
        assertThat(errors).isEmpty();
    }

    @Test
    void missingText_returnsError() {
        Map<String, Object> header = Map.of(
                "type", "header",
                "level", 2
        );
        List<ValidationError> errors = validator.validate(header, "$.header");
        assertThat(errors).hasSize(1)
                .first()
                .extracting(ValidationError::message)
                .isEqualTo("Header missing 'text'");
    }

    @Test
    void invalidLevel_returnsError() {
        Map<String, Object> header = Map.of(
                "type", "header",
                "text", "Title",
                "level", 10
        );
        List<ValidationError> errors = validator.validate(header, "$.header");
        assertThat(errors).hasSize(1)
                .first()
                .extracting(ValidationError::message)
                .isEqualTo("'level' must be between 1 and 6");
    }

    @Test
    void nullComponent_throwsException() {
        assertThatThrownBy(() -> validator.validate(null, "$.header"))
                .isInstanceOf(TemplateValidationException.class)
                .hasMessageContaining("$.header cannot be null");
    }
}
