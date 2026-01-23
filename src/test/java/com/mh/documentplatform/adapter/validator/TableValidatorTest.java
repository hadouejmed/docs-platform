package com.mh.documentplatform.adapter.validator;

import com.mh.documentplatform.core.validation.ValidationError;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class TableValidatorTest {

    private final TableValidator validator = new TableValidator();

    @Test
    void validTable() {
        Map<String, Object> table = Map.of(
                "type", "table",
                "columns", List.of("A", "B"),
                "rows", List.of(
                        List.of("1", "2"),
                        List.of("3", "4")
                )
        );

        List<ValidationError> errors = validator.validate(table, "table");
        assertThat(errors).isEmpty();
    }

    @Test
    void missingColumns() {
        Map<String, Object> table = Map.of(
                "type", "table",
                "rows", List.of(List.of("1", "2"))
        );

        List<ValidationError> errors = validator.validate(table, "table");
        assertThat(errors).extracting(ValidationError::message)
                .contains("'columns' must be non-empty array");
    }

    @Test
    void rowLengthMismatch() {
        Map<String, Object> table = Map.of(
                "type", "table",
                "columns", List.of("A", "B"),
                "rows", List.of(List.of("1"))
        );

        List<ValidationError> errors = validator.validate(table, "table");
        assertThat(errors).extracting(ValidationError::message)
                .contains("Row length must match columns");
    }

    @Test
    void hasChildren() {
        Map<String, Object> table = Map.of(
                "type", "table",
                "columns", List.of("A"),
                "rows", List.of(List.of("1")),
                "children", List.of()
        );

        List<ValidationError> errors = validator.validate(table, "table");
        assertThat(errors).extracting(ValidationError::message)
                .contains("Table cannot have children");
    }
}
