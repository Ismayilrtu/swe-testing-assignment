package com.quickcalc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Quick-Calc Application Entry Point.
 * Run with: mvn spring-boot:run
 * API available at: http://localhost:8080/api/calc
 */
@SpringBootApplication
public class QuickCalcApplication {

    public static void main(String[] args) {
        SpringApplication.run(QuickCalcApplication.class, args);
    }
}
