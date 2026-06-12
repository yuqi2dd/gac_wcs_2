package com.worldline.wcs.batch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;

@SpringBootApplication(scanBasePackages = "com.worldline.wcs")
@EnableAutoConfiguration(exclude = HibernateJpaAutoConfiguration.class)
public class WcsBatchApplication {

    public static void main(String[] args) {
        SpringApplication.run(WcsBatchApplication.class, args);
    }
}
