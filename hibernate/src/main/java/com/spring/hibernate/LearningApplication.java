package com.spring.hibernate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LearningApplication {

	public static void main(String[] args) {

		for(int i=0;i<=10;i++)
		{
			System.out.println(i);
		}
		SpringApplication.run(LearningApplication.class, args);
	}

}
