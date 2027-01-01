package com.example.aop.advice;

import java.lang.reflect.Method;

import org.springframework.aop.ThrowsAdvice;

public class InterfaceThrowsAdvice implements ThrowsAdvice {
    public void afterThrowing(Method method, Object[] args,
                              Object target, IllegalArgumentException error) {
        System.out.println("Interface throws: " + error.getMessage());
    }
}
