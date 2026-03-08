package com.yoowkim.checkmate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@EnableKafka
@SpringBootApplication(scanBasePackages = "com.yoowkim.checkmate")
public class CheckMateEventConsumerApp {

    public static void main(String[] args) {
        SpringApplication.run(CheckMateEventConsumerApp.class, args);
    }
}
