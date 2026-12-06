package ${package}.infrastructure.config.datasource;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * {@code h2} profile {@link DataSource}, equivalent to the NestJS template's
 * {@code infrastructure/database/sqlite.database.ts} ({@code SQLiteDatabase}) — the
 * dev-default, zero-setup embedded database (spec section 3.4/5). Defining this bean
 * disables Spring Boot's autoconfigured {@code DataSource} while the {@code h2} profile
 * is active.
 */
@Configuration
public class H2DataSourceConfig {

    @Bean
    @Profile("h2")
    public DataSource dataSource(
            @Value("${symbol_dollar}{spring.datasource.url}") String url,
            @Value("${symbol_dollar}{spring.datasource.username:sa}") String username,
            @Value("${symbol_dollar}{spring.datasource.password:}") String password) {
        return DataSourceFactory.build("org.h2.Driver", url, username, password);
    }
}
