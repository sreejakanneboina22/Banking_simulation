package com.banking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main entry point for the Banking Transaction Simulator.
 *
 * @SpringBootApplication combines:
 *   @Configuration  - marks this as a Spring config source
 *   @EnableAutoConfiguration - auto-configures Spring Boot components
 *   @ComponentScan  - scans com.banking and sub-packages for beans
 *
 * @EnableScheduling activates @Scheduled methods (AlertService hourly scan).
 */
@SpringBootApplication
@EnableScheduling
public class BankingSimulatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankingSimulatorApplication.class, args);
        System.out.println("");
        System.out.println("===========================================");
        System.out.println("   === Banking Simulator STARTED ===");
        System.out.println("   API Base : http://localhost:8080/api");
        System.out.println("   H2 Console: http://localhost:8080/h2-console");
        System.out.println("===========================================");
        System.out.println("");
    }
}
