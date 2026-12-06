package com.davidskyspace.onionddd;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test: the whole Spring context (every layer, {@code DataSourceFactory} + the
 * three profile {@code XxxDataSourceConfig} beans, {@code shared}) wires up without
 * errors on the h2 profile.
 */
@SpringBootTest
class OnionDddApplicationTests {

    @Test
    void contextLoads() {
    }
}
