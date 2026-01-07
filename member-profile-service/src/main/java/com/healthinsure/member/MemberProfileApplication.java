package com.healthinsure.member;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class MemberProfileApplication {
    public static void main(String[] args) {
        SpringApplication.run(MemberProfileApplication.class, args);
    }
}
