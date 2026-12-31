package com.example.aop.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@Configuration // Registers this class as a source of bean and aspect definitions
@ComponentScan("com.example.aop") // Discovers @Component and @Aspect classes
@EnableAspectJAutoProxy // Creates proxies for beans and activates AspectJ-style advice
public class AppConfig {
}
