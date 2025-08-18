package com.artspirationbyaqsa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ArtspirationByAqsaApplication {
    public static void main(String[] args) {
        SpringApplication.run(ArtspirationByAqsaApplication.class, args);
    }

}