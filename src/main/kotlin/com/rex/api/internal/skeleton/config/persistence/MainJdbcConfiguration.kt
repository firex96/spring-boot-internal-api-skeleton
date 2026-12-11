package com.rex.api.internal.skeleton.config.persistence

import com.rex.api.internal.skeleton.converter.StringEnumReadingConverterFactory
import com.rex.api.internal.skeleton.converter.StringEnumWritingConverter
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.data.jdbc.core.convert.DataAccessStrategy
import org.springframework.data.jdbc.core.convert.DataAccessStrategyFactory
import org.springframework.data.jdbc.core.convert.JdbcConverter
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions
import org.springframework.data.jdbc.core.convert.QueryMappingConfiguration
import org.springframework.data.jdbc.repository.config.EnableJdbcRepositories
import org.springframework.data.relational.core.dialect.MySqlDialect
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import javax.sql.DataSource

@Configuration
@EnableJdbcRepositories(
    basePackages = [
        "com.rex.api.internal.skeleton.persistence.jdbc.repository.main",
    ],
    jdbcOperationsRef = "mainNamedParameterJdbcOperations",
    dataAccessStrategyRef = "mainDataAccessStrategy",
    transactionManagerRef = "mainTransactionManager",
)
class MainJdbcConfiguration {
    /** main 리포지토리의 데이터 접근 전략 — 자동 구성 기본값에 기대지 않고 연산자·방언을 고정한다(`SubJdbcConfiguration` 과 같은 모양). */
    @Bean(defaultCandidate = false)
    fun mainDataAccessStrategy(
        jdbcConverter: JdbcConverter,
        @Qualifier("mainNamedParameterJdbcOperations") operations: NamedParameterJdbcOperations,
    ): DataAccessStrategy = DataAccessStrategyFactory(
        jdbcConverter,
        operations,
        MySqlDialect.INSTANCE,
        QueryMappingConfiguration.EMPTY,
    ).create()

    @Primary
    @Bean
    fun mainJdbcTemplate(
        @Qualifier("mainDataSource") dataSource: DataSource,
    ): JdbcTemplate = JdbcTemplate(dataSource)

    @Primary
    @Bean
    fun mainNamedParameterJdbcOperations(
        @Qualifier("mainDataSource") dataSource: DataSource,
    ): NamedParameterJdbcOperations = NamedParameterJdbcTemplate(dataSource)

    @Primary
    @Bean
    fun jdbcCustomConversions(): JdbcCustomConversions = JdbcCustomConversions(
        listOf(
            StringEnumReadingConverterFactory(),
            StringEnumWritingConverter(),
        ),
    )
}