package com.example.aop.domain;

import com.example.aop.annotation.AuditedRequest;
import com.example.aop.annotation.Tracked;
import com.example.aop.annotation.Audited;
import com.example.aop.annotation.Timed;
import org.springframework.aop.framework.AopContext;
import org.springframework.stereotype.Component;

@Component // Registers this service with component scanning
@Tracked // Marks the class for @target and @within pointcuts
public class GreetingService implements GreetingApi {
    public String directSelfCall(String name) {
        return greet(name); // Internal call bypasses the proxy
    }

    public String proxiedSelfCall(String name) {
        GreetingApi proxy = (GreetingApi) AopContext.currentProxy();
        return proxy.greet(name); // Routes the internal call through the proxy
    }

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

    @Timed(label = "greeting")
    public String timedHello(String name) {
        try {
            Thread.sleep(10);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
        return "Timed Hello, " + name;
    }
}
