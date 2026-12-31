package com.example.aop.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect // Marks this class as a collection of advice and pointcuts
@Component // Registers the aspect with Spring so auto-proxy can find it
public class LoggingAspect {
    @Before("args(String)")
    public void beforeStringArgument(JoinPoint joinPoint) {
        System.out.println("args(String) match: " + joinPoint.getSignature().getName());
    }

    @Before("@args(com.example.aop.annotation.AuditedRequest)")
    public void beforeAnnotatedArgument(JoinPoint joinPoint) {
        System.out.println("@args match: " + joinPoint.getSignature().getName());
    }

    @Before("@target(com.example.aop.annotation.Tracked)")
    public void beforeTrackedTarget(JoinPoint joinPoint) {
        System.out.println("@target match: " + joinPoint.getSignature().getName());
    }

    @Before("@within(com.example.aop.annotation.Tracked)")
    public void beforeTrackedWithin(JoinPoint joinPoint) {
        System.out.println("@within match: " + joinPoint.getSignature().getName());
    }

    @Before("@annotation(com.example.aop.annotation.Audited)")
    public void beforeAnnotatedMethod(JoinPoint joinPoint) {
        System.out.println("@annotation match: " + joinPoint.getSignature().getName());
    }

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
