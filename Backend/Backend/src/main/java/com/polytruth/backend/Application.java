package com.polytruth.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class Application {

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

	// This part is crucial: It creates the "Connector" tool
	// that the Service layer uses to talk to Python.
	@Bean
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}
}