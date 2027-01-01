package com.example.aop.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@Configuration // Registers this class as a source of bean and aspect definitions
@ComponentScan("com.example.aop") // Discovers @Component and @Aspect classes
@EnableAspectJAutoProxy(proxyTargetClass = true, exposeProxy = true) // Forces CGLIB and exposes the active proxy
public class AppConfig {
}
