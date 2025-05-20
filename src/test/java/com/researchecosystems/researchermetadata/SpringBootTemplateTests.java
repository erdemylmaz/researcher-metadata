package com.researchecosystems.researchermetadata;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@SpringBootTest
class SpringBootTemplateTests {

//    @Container
//    public static PostgreSQLContainer postgreSQLContainer = (PostgreSQLContainer) (new PostgreSQLContainer("postgres:11.1")
//            .withDatabaseName("db")
//            .withUsername("sa")
//            .withPassword("sa"))
//            .withReuse(true);
//
//    static {
//        postgreSQLContainer.start();
//        System.setProperty("spring.datasource.url", postgreSQLContainer.getJdbcUrl());
//        System.setProperty("spring.datasource.username", postgreSQLContainer.getUsername());
//        System.setProperty("spring.datasource.password", postgreSQLContainer.getPassword());
//    }

    @Test
    void contextLoads() {
    }

}
