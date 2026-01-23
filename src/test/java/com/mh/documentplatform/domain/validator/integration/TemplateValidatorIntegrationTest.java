package com.mh.documentplatform.domain.validator.integration;

import com.mh.documentplatform.adapter.validator.HeaderValidator;
import com.mh.documentplatform.adapter.validator.ParagraphValidator;
import com.mh.documentplatform.adapter.validator.SectionValidator;
import com.mh.documentplatform.adapter.validator.TableValidator;
import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.domain.validator.TemplateValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class TemplateValidatorIntegrationTest {

    private TemplateValidator templateValidator;

    @BeforeEach
    void setUp() {
        var headerValidator = new HeaderValidator();
        var paragraphValidator = new ParagraphValidator();
        var tableValidator = new TableValidator();

        TemplateValidator baseValidator = new TemplateValidator(
                Map.of(
                        "header", headerValidator,
                        "paragraph", paragraphValidator,
                        "table", tableValidator
                )
        );

        var sectionValidator = new SectionValidator(baseValidator);

        templateValidator = new TemplateValidator(
                Map.of(
                        "header", headerValidator,
                        "paragraph", paragraphValidator,
                        "table", tableValidator,
                        "section", sectionValidator
                )
        );
    }

    @Test
    void validFullTemplate() {
        Map<String, Object> template = Map.of(
                "type", "document",
                "children", List.of(
                        Map.of("type", "header", "text", "Title", "level", 1),
                        Map.of("type", "paragraph", "text", "This is a paragraph."),
                        Map.of(
                                "type", "section",
                                "title", "Section 1",
                                "children", List.of(
                                        Map.of("type", "paragraph", "text", "Nested paragraph"),
                                        Map.of(
                                                "type", "table",
                                                "columns", List.of("A", "B"),
                                                "rows", List.of(
                                                        List.of("1", "2"),
                                                        List.of("3", "4")
                                                )
                                        )
                                )
                        )
                )
        );

        List<ValidationError> errors = templateValidator.validate(template);
        assertThat(errors).isEmpty();
    }

    @Test
    void templateWithMultipleErrors() {
        Map<String, Object> template = Map.of(
                "type", "document",
                "children", List.of(
                        Map.of("type", "header", "text", "Title", "level", 10), // invalid level
                        Map.of("type", "paragraph"), // missing text
                        Map.of(
                                "type", "section",
                                "title", "Section 1",
                                "children", List.of(
                                        Map.of("type", "paragraph") // missing text
                                )
                        ),
                        Map.of("type", "unknownComponent") // unknown type
                )
        );

        List<ValidationError> errors = templateValidator.validate(template);

        assertThat(errors).extracting(ValidationError::path)
                .containsExactlyInAnyOrder(
                        "document.children[0]", // header level error
                        "document.children[1]", // paragraph missing text
                        "document.children[2].children[0]", // nested paragraph missing text
                        "document.children[3]" // unknown component
                );

        assertThat(errors).extracting(ValidationError::message)
                .contains(
                        "'level' must be 1-6",
                        "Paragraph missing 'text'",
                        "Paragraph missing 'text'",
                        "Unknown component type: unknownComponent"
                );
    }

    @Test
    void invalidRootType() {
        Map<String, Object> template = Map.of(
                "type", "wrong",
                "children", List.of()
        );

        List<ValidationError> errors = templateValidator.validate(template);
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0).message()).isEqualTo("Root object must be of type 'document'");
    }

    @Test
    void rootChildrenNotList() {
        Map<String, Object> template = Map.of(
                "type", "document",
                "children", "wrong"
        );

        List<ValidationError> errors = templateValidator.validate(template);
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0).message()).isEqualTo("Root 'children' must be an array");
    }
}
