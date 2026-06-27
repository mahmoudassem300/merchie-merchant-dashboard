package com.merchie;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Application entry point.
 *
 * Located at the {@code com.merchie} base package so component scanning,
 * JPA repository discovery and entity scanning cover both the generated API
 * controllers ({@code com.merchie.api}) and the feature modules
 * ({@code com.merchie.modules.*}).
 */
@SpringBootApplication
public class MerchantDashboardApplication {

	public static void main(String[] args) {
		SpringApplication.run(MerchantDashboardApplication.class, args);
	}

}
