# Lab 6: Run after, after-returning, and after-throwing advice

## APIs

| API | What it does | When to use it |
|---|---|---|
| `@After` | Runs whether a method returns or throws | Cleanup or unconditional reporting |
| `@AfterReturning` | Runs only after a normal return | Inspect or log returned values |
| `@AfterThrowing` | Runs only when a method throws | Log or inspect exceptions |
| `pointcut` | Names the join-point expression used by advice | Explicit advice configuration |
| `returning` | Binds the normal return value to a parameter | Read a method result |
| `throwing` | Binds the thrown exception to a parameter | Read a thrown exception |

## Task

Add `validate(String)` and demonstrate all three post-invocation advice types.
The code goes in `GreetingService`, `AopApplication`, and `LoggingAspect`.

## Code

```java
public String validate(String name) {
    if ("fail".equals(name)) {
        throw new IllegalArgumentException("Name is not allowed");
    }
    return "Validated, " + name;
}
```

```java
@AfterReturning(
        pointcut = "execution(* com.example.aop.domain.GreetingService.validate(String))",
        returning = "result")
public void afterValidation(JoinPoint joinPoint, Object result) {
    System.out.println("AfterReturning: " + joinPoint.getSignature().getName()
            + ", result=" + result);
}

@AfterThrowing(
        pointcut = "execution(* com.example.aop.domain.GreetingService.validate(String))",
        throwing = "error")
public void afterValidationFailure(JoinPoint joinPoint, IllegalArgumentException error) {
    System.out.println("AfterThrowing: " + joinPoint.getSignature().getName()
            + ", error=" + error.getMessage());
}

@After("execution(* com.example.aop.domain.GreetingService.validate(String))")
public void afterValidationAlways(JoinPoint joinPoint) {
    System.out.println("After: " + joinPoint.getSignature().getName());
}
```

The application catches the expected exception and prints it.

## Run

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

Key successful output:

```text
AfterReturning: validate, result=Validated, Lab 6
After: validate
Validated, Lab 6
```

Key exceptional output:

```text
AfterThrowing: validate, error=Name is not allowed
After: validate
Caught: Name is not allowed
```

Advice order for `@AfterReturning` versus `@After` is not guaranteed unless
advice is ordered.

## Common mistake

This parameter name is mismatched:

```java
@AfterReturning(pointcut = "...", returning = "value")
public void advice(JoinPoint joinPoint, Object result)
```

The `returning` name must match the advice parameter name:

```java
@AfterReturning(pointcut = "...", returning = "result")
public void advice(JoinPoint joinPoint, Object result)
```

## Lab notes

### Part A: Theory behind the lab

```text
validate call
  -> normal return -> @AfterReturning -> @After
  -> exception -> @AfterThrowing -> @After
```

`@AfterReturning` runs only after successful completion. `@AfterThrowing`
runs only after an exception. `@After` runs for both paths, similar to
`finally`, but it is advice, not Java exception handling.

The `returning` and `throwing` values bind the return or exception to advice
parameters.

### Part B: Play around with the lab

Run:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

1. Change `"fail"` to `"Lab 6"` in the throwing call. No
   `@AfterThrowing` call occurs, while `@AfterReturning` and `@After` run.
2. Change the `IllegalArgumentException` parameter to `RuntimeException`.
   `@AfterThrowing` still matches because it is a supertype of the thrown type.
3. Intentionally change `throwing = "error"` to `throwing = "missing"`.
   The advice parameter name does not match and application startup fails;
   restore `"error"`.
