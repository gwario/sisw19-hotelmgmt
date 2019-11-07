package com.sisw19scrum3.hotelmanager.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Properties specific to Hotelmanager.
 * <p>
 * Properties are configured in the {@code application.yml} file.
 * See {@link io.github.jhipster.config.JHipsterProperties} for a good example.
 */
@ConfigurationProperties(prefix = "application", ignoreUnknownFields = false)
public class ApplicationProperties {
}
