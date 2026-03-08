package com.yoowkim.checkmate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@EnableR2dbcRepositories(basePackages = "com.yoowkim.checkmate.adapter.persistence.repository")
@SpringBootApplication(scanBasePackages = "com.yoowkim.checkmate")
public class CheckMateApp {

    public static void main(String[] args) {
        SpringApplication.run(CheckMateApp.class, args);
    }
}
