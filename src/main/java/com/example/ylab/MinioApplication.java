package com.example.ylab;

import com.example.ylab.config.MinioProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(MinioProperties.class)
public class MinioApplication {
	public static void main(String[] args) {
		SpringApplication.run(MinioApplication.class, args);
	}
}
