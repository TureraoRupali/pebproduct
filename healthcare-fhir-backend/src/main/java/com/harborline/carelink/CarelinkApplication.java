package com.harborline.carelink;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.elasticsearch.ElasticsearchRestClientAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = {
        HibernateJpaAutoConfiguration.class,
        ElasticsearchRestClientAutoConfiguration.class
})
@ConfigurationPropertiesScan
@EnableScheduling
public class CarelinkApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarelinkApplication.class, args);
    }
}
