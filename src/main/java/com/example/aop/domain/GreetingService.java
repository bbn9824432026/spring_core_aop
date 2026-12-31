package com.example.aop.domain;

import org.springframework.stereotype.Component;

@Component // Registers this service with component scanning
public class GreetingService {
    public String greet(String name) {
        return "Hello, " + name;
    }

    public String farewell(String name) {
        return "Goodbye, " + name;
    }
}
