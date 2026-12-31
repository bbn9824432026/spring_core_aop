package com.example.aop.config;

import com.example.aop.domain.GreetingService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration // Registers this class as a source of bean definitions
public class AppConfig {
    @Bean // Registers the returned GreetingService instance in the container
    public GreetingService greetingService() {
        return new GreetingService();
    }
}
