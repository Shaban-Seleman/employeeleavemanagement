package com.example.employeeleavemanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class EmployeeleavemanagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(EmployeeleavemanagementApplication.class, args);
	}

}
