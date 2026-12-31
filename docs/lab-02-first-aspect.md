# Lab 2: Enable AOP and run a before advice

## APIs

| API | What it does | When to use it |
|---|---|---|
| `@EnableAspectJAutoProxy` | Enables Spring AOP proxy creation for AspectJ-style aspects | Add once to Java configuration |
| `@ComponentScan` | Finds annotated classes under packages | Register services and aspects discovered automatically |
| `@Component` | Registers a class as a Spring bean | Plain application beans and aspects |
| `@Aspect` | Marks a bean as an aspect | Group related advice and pointcuts |
| `@Before` | Runs advice before a matched join point | Logging or validation before a method |
| `execution(...)` | Matches methods by signature | Select a method or method family |
| `JoinPoint` | Describes the intercepted invocation | Read signature, target, arguments, or location |

## Task

Reuse `GreetingService` and run a logging aspect before `greet(String)`.
The changes go in `pom.xml`, `AppConfig`, `GreetingService`, and
`src/main/java/com/example/aop/aspect/LoggingAspect.java`.

## Code

### `pom.xml`

Add AspectJ Weaver:

```xml
<properties>
    <aspectj.version>1.9.27</aspectj.version>
</properties>

<dependency>
    <groupId>org.aspectj</groupId>
    <artifactId>aspectjweaver</artifactId>
    <version>${aspectj.version}</version>
</dependency>
```

### `AppConfig.java`

```java
@Configuration
@ComponentScan("com.example.aop")
@EnableAspectJAutoProxy // Creates proxies and activates AspectJ-style advice
public class AppConfig {
}
```

### `GreetingService.java`

```java
@Component // The bean is discovered and can receive a proxy
public class GreetingService {
    public String greet(String name) {
        return "Hello, " + name;
    }
}
```

### `LoggingAspect.java`

```java
@Aspect // Marks this class as an aspect
@Component // Registers the aspect as a Spring bean
public class LoggingAspect {
    @Before("execution(* com.example.aop.domain.GreetingService.greet(String))")
    public void beforeGreeting(JoinPoint joinPoint) {
        System.out.println("Before: " + joinPoint.getSignature().getName()); // Runs before greet
    }
}
```

## Run

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

Expected output:

```text
Before: greet
Hello, Lab 1
```

## Common mistake

Broken configuration:

```java
@Configuration
@ComponentScan("com.example.aop")
public class AppConfig {
}
```

Without `@EnableAspectJAutoProxy`, Spring discovers the aspect but creates no
proxy, so `Before: greet` does not print.

Fix:

```java
@EnableAspectJAutoProxy
```

Add it beside `@Configuration` and `@ComponentScan`.

## Lab notes

### Part A: Theory behind the lab

Spring discovers `GreetingService` and `LoggingAspect` by component scanning.
`@EnableAspectJAutoProxy` asks Spring to find eligible aspects and wrap matching
beans in proxies.

Call flow:

```text
create GreetingService bean
  -> read LoggingAspect
  -> enable proxy creation
  -> greet("Lab 1") enters proxy
  -> @Before pointcut matches
  -> print "Before: greet"
  -> call original GreetingService.greet
  -> return "Hello, Lab 1"
```

The default behavior is no proxy or advice. This lab changes that by enabling
auto-proxies and adding one before-advice pointcut.

The `execution(...)` expression selects:

- `*`: any return type
- `com.example.aop.domain.GreetingService`: target class
- `greet`: method name
- `(String)`: one `String` parameter

### Part B: Play around with the lab

Run the lab:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

1. Change `greet(String)` to `greet(..)` in the pointcut. The same advice also
   matches calls with a different parameter count or type.
2. Change `@Before` to `@Before("execution(* com.example.aop.domain.GreetingService.*(..))")`.
   It should match every method on `GreetingService`, not only `greet`.
3. Temporarily remove `@EnableAspectJAutoProxy`. The code still runs, but
   `Before: greet` disappears; this breaks the intercepted behavior on purpose.
