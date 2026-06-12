package com.worldline.wcs.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.worldline.wcs")
public class WcsWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(WcsWebApplication.class, args);
    }
}
