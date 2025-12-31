package com.systemdesign.KeyValueStore.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;

import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {

    @Bean(name = "shard1DataSource")
    @Primary
    @ConfigurationProperties(prefix = "app.datasource.shard1")
    public DataSource shard1DataSource() {
        return DataSourceBuilder.create()
                .type(HikariDataSource.class)
                .build();
    }

    @Bean(name = "shard2DataSource")
    @ConfigurationProperties(prefix = "app.datasource.shard2")
    public DataSource shard2DataSource() {
        return DataSourceBuilder.create()
                .type(HikariDataSource.class)
                .build();
    }

    @Bean(name = "shard1JdbcTemplate")
    public JdbcTemplate shard1JdbcTemplate(@Qualifier("shard1DataSource") DataSource shard1DataSource) {
        return new JdbcTemplate(shard1DataSource);
    }

    @Bean(name = "shard2JdbcTemplate")
    public JdbcTemplate shard2JdbcTemplate(@Qualifier("shard2DataSource") DataSource shard2DataSource) {
        return new JdbcTemplate(shard2DataSource);
    }
}
