package ar.edu.utn.frba;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DonantesApplication {

    public static void main(String[] args) {
        SpringApplication.run(DonantesApplication.class, args);
    }
}
