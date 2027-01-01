package com.example.aop.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect // Marks this class as an ordered aspect
@Component // Registers the aspect with component scanning
@Order(1) // Runs outside order-2 aspects
public class TracingAspect {
    @Around("execution(* com.example.aop.domain.GreetingService.measure(String))")
    public Object traceMeasure(ProceedingJoinPoint joinPoint) throws Throwable {
        System.out.println("Order 1 enter: " + joinPoint.getSignature().getName());
        Object result = joinPoint.proceed();
        System.out.println("Order 1 exit: " + joinPoint.getSignature().getName());
        return result;
    }
}
