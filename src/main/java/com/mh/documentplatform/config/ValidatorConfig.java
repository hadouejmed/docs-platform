package com.mh.documentplatform.config;

import com.mh.documentplatform.adapter.validator.HeaderValidator;
import com.mh.documentplatform.adapter.validator.ParagraphValidator;
import com.mh.documentplatform.adapter.validator.SectionValidator;
import com.mh.documentplatform.adapter.validator.TableValidator;
import com.mh.documentplatform.domain.validator.ComponentValidator;
import com.mh.documentplatform.domain.validator.TemplateValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * Spring configuration for TemplateValidator and all ComponentValidators.
 */
@Configuration
public class ValidatorConfig {

    @Bean
    public HeaderValidator headerValidator() {
        return new HeaderValidator();
    }

    @Bean
    public ParagraphValidator paragraphValidator() {
        return new ParagraphValidator();
    }

    @Bean
    public TableValidator tableValidator() {
        return new TableValidator();
    }

    @Bean
    public TemplateValidator templateValidator(
            HeaderValidator headerValidator,
            ParagraphValidator paragraphValidator,
            TableValidator tableValidator
    ) {
        // Map component type -> validator
        Map<String, ComponentValidator> validators = Map.of(
                "header", headerValidator,
                "paragraph", paragraphValidator,
                "table", tableValidator
        );

        TemplateValidator templateValidator = new TemplateValidator(validators);

        // SectionValidator needs TemplateValidator for nested children
        // Register SectionValidator if you want it as a bean
        SectionValidator sectionValidator = new SectionValidator(templateValidator);
        validators = Map.of(
                "header", headerValidator,
                "paragraph", paragraphValidator,
                "table", tableValidator,
                "section", sectionValidator
        );

        return new TemplateValidator(validators);
    }

    @Bean
    public SectionValidator sectionValidator(TemplateValidator templateValidator) {
        return new SectionValidator(templateValidator);
    }
}
