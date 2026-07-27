package com.worldline.wcs.web;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.worldline.wcs")
@EntityScan(basePackages = "com.worldline.wcs.base.jpa")
@EnableJpaRepositories(basePackages = "com.worldline.wcs.base.jpa")
@EnableScheduling
public class WcsWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(WcsWebApplication.class, args);
    }
}
