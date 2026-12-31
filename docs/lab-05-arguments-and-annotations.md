# Lab 5: Match arguments and annotations

## APIs

| API | What it does | When to use it |
|---|---|---|
| `args(...)` | Matches runtime argument types | Select calls by parameter types |
| `@args(...)` | Matches annotations on runtime argument types | Select objects of annotated parameter types |
| `@target(...)` | Matches annotations on the target type | Apply advice to annotated implementation classes |
| `@within(...)` | Matches annotations on the declaring type | Apply advice to all methods in annotated types |
| `@annotation(...)` | Matches annotations on the executed method | Apply advice to annotated methods |

## Task

Add custom runtime annotations and argument-based pointcuts. The code goes in
`src/main/java/com/example/aop/annotation/` and `src/main/java/com/example/aop/domain/`,
with advice in `LoggingAspect`.

## Code

### Custom annotations

```java
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface Tracked {
}
```

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Audited {
}
```

```java
@Target({ElementType.TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface AuditedRequest {
}
```

### Annotated types and methods

```java
@Tracked
public class GreetingService {
    @Audited
    public String farewell(String name) {
        return "Goodbye, " + name;
    }

    public String greetRequest(@AuditedRequest GreetingRequest request) {
        return "Hello, " + request.name();
    }
}

@AuditedRequest
public record GreetingRequest(String name) {
}
```

### Advice

```java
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
```

## Run

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

The output includes the following argument and annotation matches:

```text
args(String) match: greet
args(String) match: farewell
@target match: greet
@within match: greet
@target match: farewell
@within match: farewell
@annotation match: farewell
@args match: greetRequest
@target match: greetRequest
@within match: greetRequest
```

The final service result is:

```text
Hello, Lab 5
```

## Common mistake

Using `@args` on a parameter type without annotating that runtime type silently
prevents a match:

```java
public String greetRequest(GreetingRequest request)
```

Annotate `GreetingRequest` at the type declaration:

```java
@AuditedRequest
public record GreetingRequest(String name) {
}
```

## Lab notes

### Part A: Theory behind the lab

Spring evaluates argument and annotation information at each join point:

```text
method call
  -> args(...) compares parameter types
  -> @args(...) inspects annotations on argument runtime types
  -> @target(...) inspects the target class
  -> @within(...) inspects the declaring class
  -> @annotation(...) inspects the executed method
```

The annotations use `RetentionPolicy.RUNTIME` because Spring inspects them at
runtime. `@args` does not inspect a method parameter declaration; it inspects
the annotation on the actual argument's type.

### Part B: Play around with the lab

Run:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

1. Remove `@AuditedRequest` from `GreetingRequest`. `@args` stops matching
   `greetRequest`, proving that runtime type annotation is required.
2. Add `@Audited` to `greetRequest(GreetingRequest)`. `@annotation` also starts
   matching that method.
3. Change `args(String)` to `args(Integer)`. String calls stop matching, and the
   advice proves the runtime parameter type is now being matched.
