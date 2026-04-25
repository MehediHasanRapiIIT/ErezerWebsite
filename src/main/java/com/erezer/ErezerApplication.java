package com.erezer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ErezerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ErezerApplication.class, args);
    }

}
