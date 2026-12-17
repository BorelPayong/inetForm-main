package fr.inetum.form;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = { "fr.inetum.form" })
public class FormExpositionApplication {

    public static void main(final String[] args) {
        SpringApplication.run(FormExpositionApplication.class, args);
    }
}
