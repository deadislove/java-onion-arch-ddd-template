package com.davidskyspace.onionddd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot bootstrap, equivalent to the NestJS template's {@code main.ts} +
 * {@code app.module.ts}. Component scanning rooted at this class's package
 * (spec section 2) picks up every layer automatically: {@code domain},
 * {@code application}, {@code infrastructure}, {@code interfaces}, {@code config}.
 * There is no central module graph to assemble, unlike the NestJS template's
 * {@code AppModule} which explicitly imports {@code UserModule} and
 * {@code ConfigMagmentModule}.
 */
@SpringBootApplication
public class OnionDddApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnionDddApplication.class, args);
    }
}
