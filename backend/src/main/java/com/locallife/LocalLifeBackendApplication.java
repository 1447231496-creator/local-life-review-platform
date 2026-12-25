package com.locallife;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.locallife.mapper")
public class LocalLifeBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(LocalLifeBackendApplication.class, args);
	}
}