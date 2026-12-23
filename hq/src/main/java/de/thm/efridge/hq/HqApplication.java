package de.thm.efridge.hq;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Independently runnable hq process. */
@SpringBootApplication
public class HqApplication {
    public static void main(String[] args) {
        SpringApplication.run(HqApplication.class, args);
    }
}
