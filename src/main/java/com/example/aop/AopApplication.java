package com.example.aop;

import com.example.aop.config.AppConfig;
import com.example.aop.domain.GreetingService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class AopApplication {
    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {
            GreetingService service = context.getBean(GreetingService.class);
            System.out.println(service.greet("Lab 1")); // Calls the bean returned by Spring
        }
    }
}
