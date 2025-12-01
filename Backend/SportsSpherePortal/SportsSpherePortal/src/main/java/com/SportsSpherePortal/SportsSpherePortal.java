package com.SportsSpherePortal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.github.cdimascio.dotenv.Dotenv;

@SpringBootApplication
public class SportsSpherePortal {

	static {
		Dotenv dotenv = Dotenv.configure()
				.directory("E:/DBMS_Project/Backend/SportsSpherePortal/SportsSpherePortal") // folder containing .env
				.ignoreIfMissing()
				.load();

		dotenv.entries().forEach(entry ->
				System.setProperty(entry.getKey(), entry.getValue())
		);
	}

	public static void main(String[] args) {

		SpringApplication.run(SportsSpherePortal.class, args);
	}

}
