package com.hirehub.hirehub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.hirehub.hirehub")
public class HirehubApplication {

	public static void main(String[] args) {
		SpringApplication.run(HirehubApplication.class, args);
	}

}
