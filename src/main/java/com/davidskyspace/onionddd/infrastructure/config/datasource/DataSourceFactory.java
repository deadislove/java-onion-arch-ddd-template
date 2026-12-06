package com.davidskyspace.onionddd.infrastructure.config.datasource;

import javax.sql.DataSource;

import org.springframework.boot.jdbc.DataSourceBuilder;

/**
 * Shared {@link DataSource}-building logic for every profile. Dispatch between
 * profiles lives in {@link H2DataSourceConfig}, {@link PostgresDataSourceConfig}, and
 * {@link MysqlDataSourceConfig}; this just builds a {@link DataSource} from a driver
 * class name plus JDBC URL/credentials, the one bit those three would otherwise repeat.
 */
public final class DataSourceFactory {

    private DataSourceFactory() {
    }

    public static DataSource build(String driverClassName, String url, String username, String password) {
        return DataSourceBuilder.create()
                .driverClassName(driverClassName)
                .url(url)
                .username(username)
                .password(password)
                .build();
    }
}
