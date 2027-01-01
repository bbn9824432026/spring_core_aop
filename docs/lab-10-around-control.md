# Lab 10: Control arguments and exceptions with around advice

## APIs

| API | What it does | When to use it |
|---|---|---|
| `@Around` | Wraps the complete invocation | Control arguments or recover exceptions |
| `ProceedingJoinPoint.proceed(Object[])` | Calls the target with replacement arguments | Change inputs before invocation |
| `JoinPoint.getKind()` | Returns the join-point kind | Confirm the intercepted invocation type |

## Task

Add `normalize(String)` and use around advice to replace arguments and recover
an `IllegalArgumentException`.

## Code

### `GreetingService.java`

```java
public String normalize(String name) {
    if ("fail".equals(name)) {
        throw new IllegalArgumentException("Cannot normalize fail");
    }
    return "Normalized, " + name;
}
```

### `LoggingAspect.java`

```java
@Around("execution(* com.example.aop.domain.GreetingService.normalize(String))")
public Object aroundNormalize(ProceedingJoinPoint joinPoint) throws Throwable {
    System.out.println("Join kind: " + joinPoint.getKind());
    Object[] args = joinPoint.getArgs();
    if (!"fail".equals(args[0])) {
        args[0] = "Lab 10";
    }
    try {
        return joinPoint.proceed(args);
    } catch (IllegalArgumentException error) {
        System.out.println("Recovered: " + error.getMessage());
        args[0] = "Lab 10";
        return "Recovered, " + args[0];
    }
}
```

### `AopApplication.java`

```java
System.out.println(service.normalize("Lab 10"));
System.out.println(service.normalize("fail"));
```

## Run

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

Expected key output:

```text
Join kind: method-execution
Normalized, Lab 10
Join kind: method-execution
Recovered: Cannot normalize fail
Recovered, Lab 10
```

## Common mistake

Changing `joinPoint.getArgs()[0]` does not pass the value:

```java
joinPoint.getArgs()[0] = "Lab 10";
return joinPoint.proceed();
```

`proceed()` with no arguments uses the original argument array and may not
use the replacement. Use:

```java
Object[] args = joinPoint.getArgs();
args[0] = "Lab 10";
return joinPoint.proceed(args);
```

## Lab notes

### Part A: Theory behind the lab

```text
normalize input
  -> around advice
  -> getKind()
  -> replace argument
  -> proceed(replacement)
  -> success or IllegalArgumentException
  -> return normal result or recovered result
```

`getKind()` identifies the join point. For Spring AOP method interception,
its value is `method-execution`. `proceed(Object[])` calls the target with
replacement arguments. Catching the exception inside around advice prevents
it from reaching the caller.

### Part B: Play around with the lab

Run:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

1. Change `args[0]` to `"Changed"` and run both calls. The target receives
   `"Changed"` instead of the caller argument.
2. Replace the catch with `throw error`. The caller receives
   `IllegalArgumentException`; the advice no longer recovers.
3. Temporarily remove the `args[0]` assignment but keep `proceed(args)`.
   The original values are passed and the `"fail"` call throws/recovery depends
   on the catch result.
