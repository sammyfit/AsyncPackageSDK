package com.supplierpkgmgmt.asyncpkg;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class AsyncpkgApplication {

	public static void main(String[] args) {
		SpringApplication.run(AsyncpkgApplication.class, args);
	}

}
