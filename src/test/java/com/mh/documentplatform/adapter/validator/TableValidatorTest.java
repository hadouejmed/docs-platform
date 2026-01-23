package com.mh.documentplatform.adapter.validator;

import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.core.validation.exception.TemplateValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class TableValidatorTest {

    private final TableValidator validator = new TableValidator();

    @Test
    void validTable_noErrors() {
        Map<String, Object> table = Map.of(
                "type", "table",
                "columns", List.of("C1", "C2"),
                "rows", List.of(List.of("R1C1", "R1C2"), List.of("R2C1", "R2C2"))
        );
        List<ValidationError> errors = validator.validate(table, "$.table");
        assertThat(errors).isEmpty();
    }

    @Test
    void rowLengthMismatch_returnsError() {
        Map<String, Object> table = Map.of(
                "type", "table",
                "columns", List.of("C1", "C2"),
                "rows", List.of(List.of("R1C1"))
        );
        List<ValidationError> errors = validator.validate(table, "$.table");
        assertThat(errors).hasSize(1)
                .first()
                .extracting(ValidationError::message)
                .isEqualTo("Row length does not match columns count");
    }

    @Test
    void nonListColumns_throwsException() {
        Map<String, Object> table = Map.of(
                "type", "table",
                "columns", "notalist",
                "rows", List.of()
        );
        assertThatThrownBy(() -> validator.validate(table, "$.table"))
                .isInstanceOf(TemplateValidationException.class);
    }
}
