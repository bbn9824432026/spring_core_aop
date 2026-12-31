# Lab 1: Spring container and bean definitions

## APIs

| API | What it does | When to use it |
|---|---|---|
| `@Configuration` | Marks a class as a source of bean definitions. | Use for Java-based Spring configuration. |
| `@Bean` | Registers the returned object with the Spring container. | Use when Spring needs to create or manage an object. |
| `AnnotationConfigApplicationContext` | Loads Java configuration and creates the container. | Use to run Spring Core without Spring Boot or XML. |
| `getBean(Class<T>)` | Resolves a bean by type. | Use when application code starts or injects a dependency. |

## Task

Create the project shell and prove that Spring creates and supplies a `GreetingService`.
The code goes in `src/main/java/com/example/aop/`.

## Code

See:

- `pom.xml`
- `src/main/java/com/example/aop/AopApplication.java`
- `src/main/java/com/example/aop/config/AppConfig.java`
- `src/main/java/com/example/aop/domain/GreetingService.java`

The complete code is a small Java configuration and a `main()` entry point.

## Run

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

Expected output:

```text
Hello, Lab 1
```

## Common mistake

Broken line:

```java
return new GreetingService();
```

inside a plain class instead of an `@Bean` method causes Spring to have no bean to resolve.
The call `context.getBean(GreetingService.class)` fails with `NoSuchBeanDefinitionException`.

Fix:

```java
@Bean
public GreetingService greetingService() {
    return new GreetingService();
}
```

Keep the method in an `@Configuration` class.

## Lab notes

This lab creates only the container shell used by every later AOP lab.

### Part A: Theory behind the lab

`@Configuration` tells Spring that `AppConfig` contains bean definitions.
`@Bean` method names become the default bean names; here the name is
`greetingService`.

The call flow is:

```text
main()
  -> AnnotationConfigApplicationContext(AppConfig.class)
  -> Spring reads @Bean greetingService()
  -> Spring creates and registers GreetingService
  -> getBean(GreetingService.class)
  -> greet("Lab 1")
```

`@Bean` does not change `GreetingService`; it controls creation and lookup.
The default behavior is a singleton: later calls to `getBean` normally return
the same instance.

### Part B: Play around with the lab

Run:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

Look for `Hello, Lab 1`.

1. Change the argument to `mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication -Dexec.args=ignored`
   and change the Java call to `greet("Spring")`. The output is
   `Hello, Spring`, because the bean method is called on the same service.

2. Add `context.getBean("greetingService", GreetingService.class)` instead of
   `getBean(GreetingService.class)`. It uses the default bean name and should
   return the same bean.

3. Intentionally remove `@Bean` from `greetingService()`. Run the application;
   `NoSuchBeanDefinitionException` proves that no container registration
   occurred.
