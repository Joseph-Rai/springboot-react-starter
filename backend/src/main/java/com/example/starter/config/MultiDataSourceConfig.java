package com.example.starter.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Primary / Secondary DataSource 분리 스켈레톤.
 *
 * <p>설정은 각각 {@code spring.datasource.primary.*}, {@code spring.datasource.secondary.*} 아래에 둔다.
 * (로컬 예시는 {@code application-dev.yml}, 테스트 예시는 {@code src/test/resources/application-test.yml})
 *
 * <p>Primary DataSource 에 {@code @Primary} 를 붙여 Spring Boot 의 자동 설정(JPA, Hibernate)이
 * 기본으로 Primary 를 바라보게 한다. Secondary 는 빈으로만 등록해 두고, 실제로 JPA/MyBatis 를
 * 연결할 때 아래 확장 가이드를 따라 붙이면 된다.
 *
 * <pre>
 * [실무 확장 가이드] Secondary DataSource 에 JPA 를 붙일 때
 *  1) Secondary 전용 Entity/Repository 패키지를 분리한다. (예: com.example.starter.secondary)
 *  2) "secondaryEntityManagerFactory" 이름의 LocalContainerEntityManagerFactoryBean 을 추가한다.
 *       - dataSource: secondaryDataSource
 *       - packagesToScan: Secondary 엔티티 패키지
 *       - persistenceUnitName: "secondary"
 *  3) "secondaryTransactionManager" 이름의 JpaTransactionManager 를 추가한다.
 *  4) 아래 @EnableJpaRepositories 를 별도 설정 클래스에 선언한다.
 *       &#64;EnableJpaRepositories(
 *           basePackages = "com.example.starter.secondary",
 *           entityManagerFactoryRef = "secondaryEntityManagerFactory",
 *           transactionManagerRef = "secondaryTransactionManager"
 *       )
 *  5) Primary 쪽도 명시적으로 정의해 auto-configuration 과 충돌하지 않게 한다.
 *       - @Primary EntityManagerFactory "entityManagerFactory" (packagesToScan: com.example.starter.domain)
 *       - @Primary JpaTransactionManager "transactionManager"
 *       - @EnableJpaRepositories(basePackages = "com.example.starter.domain",
 *             entityManagerFactoryRef = "entityManagerFactory",
 *             transactionManagerRef = "transactionManager")
 *  6) Secondary 트랜잭션은 @Transactional("secondaryTransactionManager") 처럼 이름을 명시한다.
 *
 * [참고]
 *  - Secondary 에 MyBatis/JdbcTemplate 을 쓸 때는 위 2~5 대신 SqlSessionTemplate /
 *    NamedParameterJdbcTemplate 빈에 secondaryDataSource 를 주입하면 된다.
 *  - 두 DB 를 한 트랜잭션으로 묶는 분산 트랜잭션은 이 스켈레톤 범위 밖이다.
 *    (Spring Boot 3 에서는 ChainedTransactionManager 가 제거되었다.)
 * </pre>
 */
@Configuration
public class MultiDataSourceConfig {

    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource.primary")
    public DataSourceProperties primaryDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource.primary.hikari")
    public HikariDataSource primaryDataSource(
            @Qualifier("primaryDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }

    @Bean
    @ConfigurationProperties("spring.datasource.secondary")
    public DataSourceProperties secondaryDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @ConfigurationProperties("spring.datasource.secondary.hikari")
    public HikariDataSource secondaryDataSource(
            @Qualifier("secondaryDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }
}
