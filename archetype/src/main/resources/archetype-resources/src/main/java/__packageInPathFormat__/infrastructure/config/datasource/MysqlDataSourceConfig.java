package ${package}.infrastructure.config.datasource;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/** {@code mysql} profile {@link DataSource}. */
@Configuration
public class MysqlDataSourceConfig {

    @Bean
    @Profile("mysql")
    public DataSource dataSource(
            @Value("${symbol_dollar}{spring.datasource.url}") String url,
            @Value("${symbol_dollar}{spring.datasource.username}") String username,
            @Value("${symbol_dollar}{spring.datasource.password}") String password) {
        return DataSourceFactory.build("com.mysql.cj.jdbc.Driver", url, username, password);
    }
}
