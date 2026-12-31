package com.example.aop;

import com.example.aop.config.AppConfig;
import com.example.aop.domain.GreetingRequest;
import com.example.aop.domain.GreetingService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class AopApplication {
    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {
            GreetingService service = context.getBean(GreetingService.class);
            System.out.println(service.greet("Lab 3")); // Calls through the Spring proxy
            System.out.println(service.farewell("Lab 4")); // Calls another matched method
            GreetingRequest request = new GreetingRequest("Lab 5");
            System.out.println(service.greetRequest(request)); // Calls through argument-based pointcuts
        }
    }
}
