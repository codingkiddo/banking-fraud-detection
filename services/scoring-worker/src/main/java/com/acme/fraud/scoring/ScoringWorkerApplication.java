package com.acme.fraud.scoring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ScoringWorkerApplication {
    public static void main(String[] args) {
        SpringApplication.run(ScoringWorkerApplication.class, args);
    }
}