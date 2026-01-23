package com.mh.documentplatform.adapter.validator;

import com.mh.documentplatform.core.validation.ValidationError;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class HeaderValidatorTest {

    private final HeaderValidator validator = new HeaderValidator();

    @Test
    void validHeader() {
        Map<String, Object> header = Map.of(
                "type", "header",
                "text", "Title",
                "level", 2
        );

        List<ValidationError> errors = validator.validate(header, "header");
        assertThat(errors).isEmpty();
    }

    @Test
    void missingLevel() {
        Map<String, Object> header = Map.of(
                "type", "header",
                "text", "Title"
        );

        List<ValidationError> errors = validator.validate(header, "header");
        assertThat(errors).extracting(ValidationError::message)
                .contains("Header missing 'level'");
    }

    @Test
    void invalidLevelType() {
        Map<String, Object> header = Map.of(
                "type", "header",
                "text", "Title",
                "level", "wrong"
        );

        List<ValidationError> errors = validator.validate(header, "header");
        assertThat(errors).extracting(ValidationError::message)
                .contains("'level' must be integer");
    }

    @Test
    void levelOutOfRange() {
        Map<String, Object> header = Map.of(
                "type", "header",
                "text", "Title",
                "level", 10
        );

        List<ValidationError> errors = validator.validate(header, "header");
        assertThat(errors).extracting(ValidationError::message)
                .contains("'level' must be 1-6");
    }

    @Test
    void missingText() {
        Map<String, Object> header = Map.of(
                "type", "header",
                "level", 1
        );

        List<ValidationError> errors = validator.validate(header, "header");
        assertThat(errors).extracting(ValidationError::message)
                .contains("Header missing 'text'");
    }

    @Test
    void hasChildren() {
        Map<String, Object> header = new HashMap<>();
        header.put("type", "header");
        header.put("text", "Title");
        header.put("level", 1);
        header.put("children", List.of());

        List<ValidationError> errors = validator.validate(header, "header");
        assertThat(errors).extracting(ValidationError::message)
                .contains("Header cannot have children");
    }
}
