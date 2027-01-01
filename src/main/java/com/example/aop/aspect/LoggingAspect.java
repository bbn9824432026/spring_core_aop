package com.example.aop.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.annotation.DeclareParents;
import com.example.aop.domain.GreetingCapabilities;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import com.example.aop.annotation.Timed;

@Aspect // Marks this class as a collection of advice and pointcuts
@Component // Registers the aspect with Spring so auto-proxy can find it
@Order(2) // Runs its around advice inside the outer order-1 aspect
public class LoggingAspect {
    @Around("@annotation(timed)")
    public Object aroundTimed(ProceedingJoinPoint joinPoint, Timed timed) throws Throwable {
        long start = System.nanoTime();
        Object result = joinPoint.proceed();
        long elapsed = System.nanoTime() - start;
        System.out.println("Timed[" + timed.label() + "]: "
                + joinPoint.getSignature().getName()
                + ", elapsedNs=" + elapsed);
        return result;
    }

    @Around("execution(* com.example.aop.domain.GreetingService.normalize(String))")
    public Object aroundNormalize(ProceedingJoinPoint joinPoint) throws Throwable {
        System.out.println("Join kind: " + joinPoint.getKind());
        Object[] args = joinPoint.getArgs();
        if (!"fail".equals(args[0])) {
            args[0] = "Lab 10";
        }
        try {
            return joinPoint.proceed(args);
        } catch (IllegalArgumentException error) {
            System.out.println("Recovered: " + error.getMessage());
            args[0] = "Lab 10";
            return "Recovered, " + args[0];
        }
    }

    @DeclareParents(
            value = "com.example.aop.domain.GreetingService+",
            defaultImpl = GreetingCapabilitiesImpl.class)
    public GreetingCapabilities greetingCapabilities;

    @Pointcut("execution(* com.example.aop.domain.GreetingService.*(..))")
    public void anyGreetingServiceMethod() {
    }

    @Pointcut("args(String)")
    public void stringArgument() {
    }

    @Pointcut("@target(com.example.aop.annotation.Tracked)")
    public void trackedTarget() {
    }

    @Pointcut("anyGreetingServiceMethod() && stringArgument()")
    public void serviceStringMethods() {
    }

    @Before("serviceStringMethods()")
    public void beforeNamedPointcut(JoinPoint joinPoint) {
        System.out.println("Named pointcut: " + joinPoint.getSignature().getName());
    }

    @Before("trackedTarget() || @within(com.example.aop.annotation.Tracked)")
    public void beforeOrWithin(JoinPoint joinPoint) {
        System.out.println("OR/annotation pointcut: " + joinPoint.getSignature().getName());
    }

    @Before("anyGreetingServiceMethod() && !@annotation(com.example.aop.annotation.Audited)")
    public void beforeUnAuditedServiceMethod(JoinPoint joinPoint) {
        System.out.println("NOT unaudited method: " + joinPoint.getSignature().getName());
    }

    @Around("execution(* com.example.aop.domain.GreetingService.measure(String))")
    public Object aroundMeasure(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime(); // Start timing before the target call
        try {
            Object result = joinPoint.proceed(); // Calls the original method
            long elapsed = System.nanoTime() - start;
            System.out.println("Around: " + joinPoint.getSignature().getName()
                    + ", result=" + result + ", elapsedNs=" + elapsed);
            return result;
        } catch (Throwable error) {
            long elapsed = System.nanoTime() - start;
            System.out.println("Around: " + joinPoint.getSignature().getName()
                    + ", error=" + error.getClass().getSimpleName()
                    + ", elapsedNs=" + elapsed);
            throw error;
        }
    }

    @AfterReturning(
            pointcut = "execution(* com.example.aop.domain.GreetingService.validate(String))",
            returning = "result")
    public void afterValidation(JoinPoint joinPoint, Object result) {
        System.out.println("AfterReturning: " + joinPoint.getSignature().getName()
                + ", result=" + result);
    }

    @AfterThrowing(
            pointcut = "execution(* com.example.aop.domain.GreetingService.validate(String))",
            throwing = "error")
    public void afterValidationFailure(JoinPoint joinPoint, IllegalArgumentException error) {
        System.out.println("AfterThrowing: " + joinPoint.getSignature().getName()
                + ", error=" + error.getMessage());
    }

    @After("execution(* com.example.aop.domain.GreetingService.validate(String))")
    public void afterValidationAlways(JoinPoint joinPoint) {
        System.out.println("After: " + joinPoint.getSignature().getName());
    }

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
