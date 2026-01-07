package com.healthinsure.pricing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class PricingRulesApplication {
    public static void main(String[] args) {
        SpringApplication.run(PricingRulesApplication.class, args);
    }
}
