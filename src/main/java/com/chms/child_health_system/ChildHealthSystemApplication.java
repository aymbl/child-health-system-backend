package com.chms.child_health_system;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.chms.child_health_system.mapper")
@SpringBootApplication
public class ChildHealthSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(ChildHealthSystemApplication.class, args);
	}

}
