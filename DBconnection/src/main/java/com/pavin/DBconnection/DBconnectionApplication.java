package com.pavin.DBconnection;

import com.pavin.DBconnection.Model.Alien;
import com.pavin.DBconnection.Repo.AlienRepo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class DBconnectionApplication {

	public static void main(String[] args) {
		ApplicationContext context = SpringApplication.run(DBconnectionApplication.class, args);

        Alien alien1 = context.getBean(Alien.class);
        alien1.setID(104);
        alien1.setName("pavin");
        alien1.setTech("Java");


        AlienRepo alienRepo = context.getBean(AlienRepo.class);
        alienRepo.save(alien1);

        System.out.println(alienRepo.finalAll());
	}

}
