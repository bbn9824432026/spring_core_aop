package com.example.aop.aspect;

import java.util.Arrays;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect // Marks this class as a collection of advice and pointcuts
@Component // Registers the aspect with Spring so auto-proxy can find it
public class LoggingAspect {
    @Before("execution(* com.example.aop.domain.GreetingService.greet(String))")
    public void beforeGreeting(JoinPoint joinPoint) {
        Signature signature = joinPoint.getSignature(); // Identifies the intercepted method
        System.out.println("Signature: " + signature.getName());
        System.out.println("Declaring type: " + signature.getDeclaringTypeName());
        System.out.println("Arguments: " + Arrays.toString(joinPoint.getArgs())); // Reads method parameters
        System.out.println("Target: " + joinPoint.getTarget().getClass().getName()); // The original bean
        System.out.println("Proxy: " + joinPoint.getThis().getClass().getName()); // The bean exposed to caller
    }
}
