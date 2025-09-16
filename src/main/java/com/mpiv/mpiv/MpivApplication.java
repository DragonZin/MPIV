package com.mpiv.mpiv;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class MpivApplication {

	public static void main(String[] args) {
		SpringApplication.run(MpivApplication.class, args);
	}

}
