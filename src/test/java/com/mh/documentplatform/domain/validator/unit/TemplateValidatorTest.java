package com.mh.documentplatform.domain.validator.unit;

import com.mh.documentplatform.core.validation.ValidationError;
import com.mh.documentplatform.domain.validator.ComponentValidator;
import com.mh.documentplatform.domain.validator.TemplateValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class TemplateValidatorTest {

    private TemplateValidator templateValidator;
    private ComponentValidator mockHeaderValidator;
    private ComponentValidator mockParagraphValidator;

    @BeforeEach
    void setUp() {
        mockHeaderValidator = mock(ComponentValidator.class);
        mockParagraphValidator = mock(ComponentValidator.class);

        templateValidator = new TemplateValidator(
                Map.of(
                        "header", mockHeaderValidator,
                        "paragraph", mockParagraphValidator
                )
        );
    }

    @Test
    void validEmptyDocument() {
        Map<String, Object> template = Map.of(
                "type", "document",
                "children", List.of()
        );

        List<ValidationError> errors = templateValidator.validate(template);
        assertThat(errors).isEmpty();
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

    @Test
    void delegatesToComponentValidator() {
        Map<String, Object> template = Map.of(
                "type", "document",
                "children", List.of(
                        Map.of("type", "header"),
                        Map.of("type", "paragraph")
                )
        );

        when(mockHeaderValidator.validate(any(), anyString())).thenReturn(List.of());
        when(mockParagraphValidator.validate(any(), anyString())).thenReturn(List.of());

        List<ValidationError> errors = templateValidator.validate(template);
        assertThat(errors).isEmpty();

        verify(mockHeaderValidator).validate(eq(Map.of("type", "header")), eq("document.children[0]"));
        verify(mockParagraphValidator).validate(eq(Map.of("type", "paragraph")), eq("document.children[1]"));
    }

    @Test
    void unknownComponentType() {
        Map<String, Object> template = Map.of(
                "type", "document",
                "children", List.of(
                        Map.of("type", "unknown")
                )
        );

        List<ValidationError> errors = templateValidator.validate(template);
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0).message()).isEqualTo("Unknown component type: unknown");
        assertThat(errors.get(0).path()).isEqualTo("document.children[0]");
    }

    @Test
    void aggregatesErrorsFromValidators() {
        Map<String, Object> template = Map.of(
                "type", "document",
                "children", List.of(
                        Map.of("type", "header"),
                        Map.of("type", "paragraph")
                )
        );

        ValidationError error1 = new ValidationError("document.children[0]", "Header error");
        ValidationError error2 = new ValidationError("document.children[1]", "Paragraph error");

        when(mockHeaderValidator.validate(any(), anyString())).thenReturn(List.of(error1));
        when(mockParagraphValidator.validate(any(), anyString())).thenReturn(List.of(error2));

        List<ValidationError> errors = templateValidator.validate(template);
        assertThat(errors).containsExactly(error1, error2);
    }
}
