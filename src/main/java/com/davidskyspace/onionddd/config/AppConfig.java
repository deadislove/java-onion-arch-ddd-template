package com.davidskyspace.onionddd.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * App-level settings, equivalent to the NestJS template's {@code config/config.service.ts}
 * (there backed by {@code @nestjs/config}'s {@code ConfigService}). Spring Boot's
 * {@code @ConfigurationProperties} binding is the idiomatic replacement: values come
 * from {@code application.yml} / environment variables under the {@code app.*} prefix,
 * with no hand-written config service class needed (spec section 2's {@code config/}
 * package).
 */
@Configuration
@ConfigurationProperties(prefix = "app")
public class AppConfig {

    /**
     * Worked example of an app-wide setting that isn't a database credential, mirroring
     * the shape of the NestJS template's {@code JWT_SECRET} env var without actually
     * wiring up authentication (Spring Security is an open item, spec section 8).
     */
    private String defaultCategory = "default";

    public String getDefaultCategory() {
        return defaultCategory;
    }

    public void setDefaultCategory(String defaultCategory) {
        this.defaultCategory = defaultCategory;
    }
}
