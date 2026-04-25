package com.manhhiepxyz.englishlearning;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.manhhiepxyz.englishlearning.config.JwtProperties;

@SpringBootApplication
@EnableConfigurationProperties(JwtProperties.class)
@EnableAsync
@EnableScheduling
public class EnglishlearningApplication {

	public static void main(String[] args) {
		SpringApplication.run(EnglishlearningApplication.class, args);
	}

}
