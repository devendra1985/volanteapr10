package com.example.volante.dandelion.config;

import com.example.volante.TemplateMapper;
import com.example.volante.VolanteMappingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers Volante engine beans into the Spring application context.
 *
 * <ul>
 *   <li>{@link VolanteMappingService} — thin executor: {@code volante.transform(source, mapper)}</li>
 *   <li>{@link TemplateMapper} — Jackson-based rule engine; auto-wired into generated mappers</li>
 * </ul>
 */
@Configuration
public class VolanteConfig {

    @Bean
    public VolanteMappingService volanteMappingService() {
        return new VolanteMappingService();
    }

    /**
     * Uses the Spring-auto-configured {@link ObjectMapper} so that the same
     * Jackson settings (property inclusion, naming strategy, etc.) apply both
     * in REST serialisation and inside the template mapper.
     */
    @Bean
    public TemplateMapper templateMapper(ObjectMapper objectMapper) {
        return new TemplateMapper(objectMapper);
    }
}
