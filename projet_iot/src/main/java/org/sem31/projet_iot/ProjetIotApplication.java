package org.sem31.projet_iot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ProjetIotApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProjetIotApplication.class, args);
	}

}
