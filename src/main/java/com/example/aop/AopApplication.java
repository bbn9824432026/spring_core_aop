package com.example.aop;

import com.example.aop.advice.InterfaceAfterReturningAdvice;
import com.example.aop.advice.InterfaceBeforeAdvice;
import com.example.aop.advice.InterfaceThrowsAdvice;
import com.example.aop.advice.InterfaceMethodInterceptor;
import com.example.aop.advice.ValidateMethodPointcut;
import com.example.aop.config.AppConfig;
import com.example.aop.domain.GreetingApi;
import com.example.aop.domain.GreetingCapabilities;
import com.example.aop.domain.GreetingRequest;
import com.example.aop.domain.GreetingService;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.aop.support.NameMatchMethodPointcut;
import org.springframework.aop.framework.Advised;
import org.springframework.aop.support.DefaultPointcutAdvisor;
import org.springframework.aop.Advisor;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class AopApplication {
    public static void main(String[] args) throws Exception {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {
            GreetingService service = context.getBean("greetingService", GreetingService.class);
            GreetingApi greetingApi = context.getBean("greetingService", GreetingApi.class);
            System.out.println("CGLIB proxy: " + AopUtils.isCglibProxy(service));
            System.out.println("JDK proxy: " + AopUtils.isJdkDynamicProxy(greetingApi));
            System.out.println(service.greet("Lab 3")); // Calls through the Spring proxy
            System.out.println(service.farewell("Lab 4")); // Calls another matched method
            GreetingRequest request = new GreetingRequest("Lab 5");
            System.out.println(service.greetRequest(request)); // Calls through argument-based pointcuts
            System.out.println(service.validate("Lab 6")); // Runs after-returning advice
            try {
                service.validate("fail"); // Throws and runs after-throwing advice
            } catch (IllegalArgumentException exception) {
                System.out.println("Caught: " + exception.getMessage());
            }
            System.out.println(service.measure("Lab 7")); // Runs through around advice
            GreetingCapabilities capabilities = (GreetingCapabilities) service;
            System.out.println(capabilities.cheer("Lab 9")); // Runs the introduced interface
            System.out.println(service.normalize("Lab 10")); // Uses argument replacement
            System.out.println(service.normalize("fail")); // Uses exception recovery
            System.out.println(service.timedHello("Lab 12")); // Uses annotation-based timing
            System.out.println("Direct: " + service.directSelfCall("Lab 14"));
            System.out.println("Proxied: " + service.proxiedSelfCall("Lab 14"));

            ProxyFactory proxyFactory = new ProxyFactory(new GreetingService());
            proxyFactory.setProxyTargetClass(true);
            proxyFactory.addAdvice(new InterfaceBeforeAdvice());
            proxyFactory.addAdvice(new InterfaceAfterReturningAdvice());
            proxyFactory.addAdvice(new InterfaceThrowsAdvice());
            GreetingService factoryProxy = (GreetingService) proxyFactory.getProxy();

            System.out.println(factoryProxy.validate("Lab 15"));
            try {
                factoryProxy.validate("fail");
            } catch (IllegalArgumentException exception) {
                System.out.println("Caught interface throws: " + exception.getMessage());
            }

            ProxyFactory interceptorFactory = new ProxyFactory(new GreetingService());
            interceptorFactory.setProxyTargetClass(true);
            interceptorFactory.addAdvice(new InterfaceMethodInterceptor());
            GreetingService interceptorProxy =
                    (GreetingService) interceptorFactory.getProxy();

            System.out.println(interceptorProxy.measure("Lab 16"));
            System.out.println(interceptorProxy.validate("fail"));

            ValidateMethodPointcut validatePointcut = new ValidateMethodPointcut();
            NameMatchMethodPointcut namePointcut = new NameMatchMethodPointcut();
            namePointcut.setMappedName("measure");

            System.out.println("Custom validate match: "
                    + validatePointcut.matches(
                        GreetingService.class.getMethod("validate", String.class),
                        GreetingService.class));
            System.out.println("Name measure match: "
                    + namePointcut.matches(
                        GreetingService.class.getMethod("measure", String.class),
                        GreetingService.class));

            Advisor validateAdvisor =
                    new DefaultPointcutAdvisor(
                            validatePointcut,
                            new InterfaceBeforeAdvice());

            ProxyFactory advisorFactory = new ProxyFactory(new GreetingService());
            advisorFactory.setProxyTargetClass(true);
            advisorFactory.addAdvisor(validateAdvisor);
            GreetingService advisorProxy =
                    (GreetingService) advisorFactory.getProxy();

            System.out.println(advisorProxy.validate("Lab 18"));
            System.out.println(advisorProxy.measure("Lab 18"));

            GreetingService factoryBeanProxy =
                    context.getBean("greetingProxyFactory", GreetingService.class);
            System.out.println("Factory bean proxy: "
                    + AopUtils.isAopProxy(factoryBeanProxy));

            Advised advised = (Advised) advisorProxy;
            System.out.println("Advised: " + (advised.isProxyTargetClass()
                    ? "CGLIB target class"
                    : "interface proxy"));
            System.out.println("Advisors: " + advised.getAdvisors().length);
            System.out.println(factoryBeanProxy.validate("Lab 20"));
        }
    }
}
