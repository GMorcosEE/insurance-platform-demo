package com.healthinsure.member;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class MemberProfileApplication {
    public static void main(String[] args) {
        SpringApplication.run(MemberProfileApplication.class, args);
    }
}
