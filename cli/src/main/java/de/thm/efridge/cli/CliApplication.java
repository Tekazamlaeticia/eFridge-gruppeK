package de.thm.efridge.cli;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;

/** Independently runnable cli process. */
@SpringBootApplication
public class CliApplication {
    public static void main(String[] args) {
        SpringApplication.run(CliApplication.class, args);
    }

    @Bean
    CommandLineRunner showSetup() {
        return args -> System.out.println("[CLI] eFridge CLI ready. Order and ticket commands are planned.");
    }
}
