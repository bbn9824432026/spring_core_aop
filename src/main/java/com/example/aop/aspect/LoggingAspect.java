package com.example.aop.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect // Marks this class as a collection of advice and pointcuts
@Component // Registers the aspect with Spring so auto-proxy can find it
public class LoggingAspect {
    @Before("execution(* com.example.aop.domain.GreetingService.*(String))")
    public void beforeGreetingMethod(JoinPoint joinPoint) {
        System.out.println("execution match: " + joinPoint.getSignature().getName());
    }

    @Before("within(com.example.aop.domain.GreetingService)")
    public void beforeAnyMethodInService(JoinPoint joinPoint) {
        System.out.println("within match: " + joinPoint.getSignature().getName());
    }

    @Before("target(com.example.aop.domain.GreetingService) && bean(greetingService)")
    public void beforeTargetAndBean(JoinPoint joinPoint) {
        System.out.println("target + bean match: " + joinPoint.getSignature().getName());
    }
}
