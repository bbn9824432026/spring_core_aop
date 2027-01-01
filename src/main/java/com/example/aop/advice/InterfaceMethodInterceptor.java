package com.example.aop.advice;

import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;

public class InterfaceMethodInterceptor implements MethodInterceptor {
    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        long start = System.nanoTime();
        try {
            Object result = invocation.proceed();
            System.out.println("MethodInterceptor: " + invocation.getMethod().getName()
                    + ", result=" + result
                    + ", elapsedNs=" + (System.nanoTime() - start));
            return result;
        } catch (IllegalArgumentException error) {
            System.out.println("MethodInterceptor recovered: " + error.getMessage());
            return "Interceptor recovered";
        }
    }
}
