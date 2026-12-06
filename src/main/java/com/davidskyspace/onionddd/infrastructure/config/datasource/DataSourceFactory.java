package com.davidskyspace.onionddd.infrastructure.config.datasource;

import javax.sql.DataSource;

import org.springframework.boot.jdbc.DataSourceBuilder;

/**
 * Shared {@link DataSource}-building logic for every profile, equivalent to the NestJS
 * template's {@code infrastructure/database/database.factory.ts}
 * ({@code DatabaseFactory.createDatabaseConnection(dbType)}). The NestJS version
 * dispatches on a {@code dbType} string at runtime with a {@code switch}; Spring's
 * idiomatic equivalent is {@code @Profile}-scoped {@code @Bean} methods, so the
 * dispatch itself moved to {@link H2DataSourceConfig}, {@link PostgresDataSourceConfig},
 * and {@link MysqlDataSourceConfig} (one {@code @Profile} each). What stays here is the
 * one bit of actual duplication those three would otherwise repeat: building a
 * {@link DataSource} from a driver class name plus JDBC URL/credentials (spec section
 * 3.4).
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
