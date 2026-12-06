package ${package}.infrastructure.config.datasource;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * {@code postgres} profile {@link DataSource}, equivalent to the NestJS template's
 * {@code infrastructure/database/postgresql.database.ts} ({@code PostgresDatabase})
 * (spec section 3.4/5).
 */
@Configuration
public class PostgresDataSourceConfig {

    @Bean
    @Profile("postgres")
    public DataSource dataSource(
            @Value("${symbol_dollar}{spring.datasource.url}") String url,
            @Value("${symbol_dollar}{spring.datasource.username}") String username,
            @Value("${symbol_dollar}{spring.datasource.password}") String password) {
        return DataSourceFactory.build("org.postgresql.Driver", url, username, password);
    }
}
