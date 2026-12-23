package com.spring.spring_ai_demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class SpringAiDemoApplication {

	public static void main(String[] args) {
		// PostgreSQL rejects the legacy Asia/Calcutta timezone sent by some JVM setups.
		TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
		SpringApplication.run(SpringAiDemoApplication.class, args);
	}

}
