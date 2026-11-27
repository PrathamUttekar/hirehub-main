package com.hirehub.hirehub.config;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.cfg.DateTimeFeature;

/**
 * Spring Boot 4 uses Jackson 3.x. The old property
 * {@code spring.jackson.serialization.write-dates-as-timestamps} is invalid
 * (that enum moved to {@link DateTimeFeature}). Use
 * {@code spring.jackson.datatype.datetime.write-dates-as-timestamps} in
 * application.properties, or this bean.
 */
@Configuration
public class JacksonConfig {

    @Bean
    JsonMapperBuilderCustomizer hirehubJacksonCustomizer() {
        return builder -> builder.disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS);
    }
}
