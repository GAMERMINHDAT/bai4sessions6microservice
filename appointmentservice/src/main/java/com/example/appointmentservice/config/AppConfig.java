package com.example.appointmentservice.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AppConfig {

    @Bean
    @LoadBalanced  // Quan trọng: cho phép gọi service thông qua tên service trên Eureka
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}