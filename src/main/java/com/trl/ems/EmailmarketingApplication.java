package com.trl.ems;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync
@EnableScheduling
public class EmailmarketingApplication {

	public static void main(String[] args) {
		SpringApplication.run(EmailmarketingApplication.class, args);
	}

}
