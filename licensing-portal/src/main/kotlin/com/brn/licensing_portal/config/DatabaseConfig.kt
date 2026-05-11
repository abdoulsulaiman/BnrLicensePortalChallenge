package com.brn.licensing_portal.config


import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.jdbc.datasource.DriverManagerDataSource
import org.springframework.orm.jpa.JpaTransactionManager
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.annotation.EnableTransactionManagement
import javax.sql.DataSource

@Configuration
@EnableTransactionManagement
class DatabaseConfig {

    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource")
    fun dataSourceProperties(): DataSourceProperties {
        return DataSourceProperties()
    }

    @Bean
    @Primary
    fun dataSource(
        properties: DataSourceProperties
    ): DataSource {

        val dataSource = DriverManagerDataSource()

        dataSource.setDriverClassName(
            properties.driverClassName
        )

        dataSource.url = properties.url
        dataSource.username = properties.username
        dataSource.password = properties.password

        return dataSource
    }

    @Bean
    fun transactionManager(
        dataSource: DataSource
    ): PlatformTransactionManager {

        val transactionManager = JpaTransactionManager()

        transactionManager.dataSource = dataSource

        return transactionManager
    }
}