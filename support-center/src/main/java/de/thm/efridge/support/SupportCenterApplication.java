package de.thm.efridge.support;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Independently runnable support-center process. */
@SpringBootApplication
public class SupportCenterApplication {
    public static void main(String[] args) {
        SpringApplication.run(SupportCenterApplication.class, args);
    }
}
