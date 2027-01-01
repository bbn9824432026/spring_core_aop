package com.example.aop.config;

import com.example.aop.advice.InterfaceBeforeAdvice;
import com.example.aop.domain.GreetingService;
import org.springframework.aop.support.DefaultPointcutAdvisor;
import org.springframework.aop.support.NameMatchMethodPointcut;
import org.springframework.aop.framework.autoproxy.DefaultAdvisorAutoProxyCreator;
import org.springframework.aop.framework.autoproxy.BeanNameAutoProxyCreator;
import org.springframework.aop.Advisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.aop.framework.ProxyFactoryBean;

@Configuration // Registers this class as a source of bean and aspect definitions
@ComponentScan("com.example.aop") // Discovers @Component and @Aspect classes
@EnableAspectJAutoProxy(proxyTargetClass = true, exposeProxy = true) // Forces CGLIB and exposes the active proxy
public class AppConfig {
    @Bean
    public ProxyFactoryBean greetingProxyFactory() {
        ProxyFactoryBean factory = new ProxyFactoryBean();
        factory.setTarget(new GreetingService());
        factory.setProxyTargetClass(true);
        factory.setInterceptorNames("interfaceBeforeAdvice");
        return factory;
    }

    @Bean
    public static InterfaceBeforeAdvice interfaceBeforeAdvice() {
        return new InterfaceBeforeAdvice();
    }

    @Bean
    public static Advisor timedHelloAdvisor() {
        NameMatchMethodPointcut pointcut = new NameMatchMethodPointcut();
        pointcut.setMappedName("timedHello");
        return new DefaultPointcutAdvisor(pointcut, interfaceBeforeAdvice());
    }

    @Bean
    public static DefaultAdvisorAutoProxyCreator defaultAdvisorAutoProxyCreator() {
        DefaultAdvisorAutoProxyCreator creator = new DefaultAdvisorAutoProxyCreator();
        creator.setProxyTargetClass(true);
        return creator;
    }

    @Bean
    public static BeanNameAutoProxyCreator greetingBeanNameAutoProxyCreator() {
        BeanNameAutoProxyCreator creator = new BeanNameAutoProxyCreator();
        creator.setBeanNames("legacyGreetingService");
        creator.setInterceptorNames("interfaceBeforeAdvice");
        return creator;
    }
}
