package com.snippet.gig;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class GigApplication {

	public static void main(String[] args) {
		SpringApplication.run(GigApplication.class, args);
	}

}
