package com.codecrafthub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CodeCraftHub — A personalized learning platform for developers.
 * 
 * This is the entry point of the Spring Boot application.
 * 
 * @SpringBootApplication does three things:
 *   1. @Configuration   — Allows defining beans (objects managed by Spring)
 *   2. @ComponentScan   — Auto-discovers classes annotated with @Service, @Controller, etc.
 *   3. @EnableAutoConfiguration — Automatically configures Spring based on dependencies
 * 
 * To run the app:
 *   - From IDE: Run this main() method
 *   - From terminal: ./mvnw spring-boot:run
 * 
 * Once running, the API is available at: http://localhost:8080/api/courses
 */
@SpringBootApplication
public class CodecrafthubApplication {

	public static void main(String[] args) {
		SpringApplication.run(CodecrafthubApplication.class, args);
	}

}
