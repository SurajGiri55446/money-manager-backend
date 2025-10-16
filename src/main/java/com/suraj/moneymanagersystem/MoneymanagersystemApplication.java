package com.suraj.moneymanagersystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class MoneymanagersystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(MoneymanagersystemApplication.class, args);
	}

}
