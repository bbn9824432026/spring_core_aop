package com.example.aop.domain;

import com.example.aop.annotation.AuditedRequest;
import com.example.aop.annotation.Tracked;
import com.example.aop.annotation.Audited;
import org.springframework.stereotype.Component;

@Component // Registers this service with component scanning
@Tracked // Marks the class for @target and @within pointcuts
public class GreetingService {
    public String greet(String name) {
        return "Hello, " + name;
    }

    @Audited // Marks this method for an @annotation pointcut
    public String farewell(String name) {
        return "Goodbye, " + name;
    }

    public String greetRequest(@AuditedRequest GreetingRequest request) {
        return "Hello, " + request.name();
    }

    public String validate(String name) {
        if ("fail".equals(name)) {
            throw new IllegalArgumentException("Name is not allowed");
        }
        return "Validated, " + name;
    }

    public String measure(String name) {
        try {
            Thread.sleep(20);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
        return "Measured, " + name;
    }

    public String normalize(String name) {
        if ("fail".equals(name)) {
            throw new IllegalArgumentException("Cannot normalize fail");
        }
        return "Normalized, " + name;
    }
}
