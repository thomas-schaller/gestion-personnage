package fr.gestionpersonnage.bootstrap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "fr.gestionpersonnage")
public class ApplicationGestionPersonnages {
    public static void main(String[] args) {
        SpringApplication.run(ApplicationGestionPersonnages.class, args);
    }
}
