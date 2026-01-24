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

        // Base validator for top-level components
        TemplateValidator baseValidator = new TemplateValidator(
                Map.of(
                        "header", headerValidator,
                        "paragraph", paragraphValidator,
                        "table", tableValidator
                )
        );

        // Section validator uses base validator for its children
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
    void validTemplate_noErrors() {
        Map<String, Object> template = Map.of(
                "type", "document",
                "children", List.of(
                        Map.of("type", "header", "text", "Title", "level", 1),
                        Map.of("type", "paragraph", "text", "Some paragraph"),
                        Map.of(
                                "type", "section",
                                "title", "Section 1",
                                "children", List.of(
                                        Map.of("type", "paragraph", "text", "Nested paragraph")
                                )
                        )
                )
        );

        List<ValidationError> errors = templateValidator.validate(template);
        assertThat(errors).isEmpty();
    }

    @Test
    void nestedSectionWithInvalidChild_returnsErrors() {
        Map<String, Object> template = Map.of(
                "type", "document",
                "children", List.of(
                        Map.of(
                                "type", "section",
                                "title", "Section",
                                "children", List.of(
                                        Map.of("type", "paragraph") // missing 'text'
                                )
                        )
                )
        );

        List<ValidationError> errors = templateValidator.validate(template);
        assertThat(errors)
                .anyMatch(e -> e.path().contains("children[0].children[0]"));
    }

    @Test
    void multipleUnknownComponents_returnsErrors() {
        Map<String, Object> template = Map.of(
                "type", "document",
                "children", List.of(
                        Map.of("type", "unknown1"),
                        Map.of("type", "unknown2")
                )
        );

        List<ValidationError> errors = templateValidator.validate(template);
        assertThat(errors)
                .anyMatch(e -> e.message().contains("Unknown component type: unknown1"));
        assertThat(errors)
                .anyMatch(e -> e.message().contains("Unknown component type: unknown2"));
    }
}
