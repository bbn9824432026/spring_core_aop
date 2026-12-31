package com.example.aop.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect // Marks this class as a collection of advice and pointcuts
@Component // Registers the aspect with Spring so auto-proxy can find it
public class LoggingAspect {
    @Before("execution(* com.example.aop.domain.GreetingService.greet(String))")
    public void beforeGreeting(JoinPoint joinPoint) {
        System.out.println("Before: " + joinPoint.getSignature().getName()); // Runs before greet
    }
}
