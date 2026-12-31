# Lab 4: Match methods with execution, within, target, and bean

## APIs

| API | What it does | When to use it |
|---|---|---|
| `execution(...)` | Matches a method signature | Precise method or return-type matching |
| `within(...)` | Matches methods declared in a type | Select all methods in a class |
| `target(...)` | Matches the proxy's target type | Apply advice to Spring target beans |
| `bean(...)` | Matches a Spring bean name or pattern | Apply advice to selected registered beans |
| `&&` | Combines pointcuts with AND | Require multiple match conditions |

## Task

Add `farewell(String)` and show `execution`, `within`, `target`, and `bean`
pointcuts in `LoggingAspect`.

## Code

### `GreetingService.java`

```java
public String farewell(String name) {
    return "Goodbye, " + name;
}
```

### `LoggingAspect.java`

```java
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
```

### `AopApplication.java`

```java
System.out.println(service.greet("Lab 3"));
System.out.println(service.farewell("Lab 4"));
```

## Run

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

Expected output:

```text
execution match: greet
within match: greet
target + bean match: greet
Hello, Lab 3
execution match: farewell
within match: farewell
target + bean match: farewell
Goodbye, Lab 4
```

## Common mistake

An incomplete signature can match nothing or be invalid:

```java
@Before("execution(GreetingService.greet(..))")
```

Use an explicit wildcard and fully qualified type:

```java
@Before("execution(* com.example.aop.domain.GreetingService.greet(..))")
```

## Lab notes

### Part A: Theory behind the lab

```text
greet/farewell call
  -> proxy
  -> execution(...) match
  -> within(...) match
  -> target(...) AND bean(...) match
  -> original method
```

`execution(...)` matches method signatures. `within(...)` matches methods in a
declaring type. `target(...)` matches the original target bean type.
`bean(greetingService)` matches Spring's default bean name.
`&&` requires both `target` and `bean` expressions to match.

Lab 3 matched only `greet(String)`. Lab 4 matches every `String`-parameter
method in `GreetingService` and demonstrates bean/target matching.

### Part B: Play around with the lab

Run:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

1. Change `* ...GreetingService.*(String)` to
   `* ...GreetingService.greet(..)`. Only `greet` matches.
2. Change `bean(greetingService)` to `bean(greeting*)`. The combined pointcut
   should still match because Spring supports bean-name wildcard patterns.
3. Temporarily change `&&` to `||` in the target-and-bean pointcut. It becomes
   an OR match and is less restrictive; restore `&&` afterward.
