# Lab 11: Order aspects and around advice

## APIs

| API | What it does | When to use it |
|---|---|---|
| `@Aspect` | Marks a bean as an aspect | Group ordered advice |
| `@Order` | Assigns a precedence to an aspect or advice | Control when advice executes |
| `Ordered.getValue()` | Returns the configured precedence | Inspect order programmatically |

## Customization point

Default: aspects have no explicit precedence and their relative order is
unspecified. This lab adds `@Order(1)` and `@Order(2)`.

- Lower value: outer advice; enter first and exit last.
- Higher value: inner advice; enter later and exit first.

## Task

Add `TracingAspect` around `measure(String)`, then order it outside
`LoggingAspect`.

## Code

```java
@Aspect
@Component
@Order(1)
public class TracingAspect {
    @Around("execution(* com.example.aop.domain.GreetingService.measure(String))")
    public Object traceMeasure(ProceedingJoinPoint joinPoint) throws Throwable {
        System.out.println("Order 1 enter: " + joinPoint.getSignature().getName());
        Object result = joinPoint.proceed();
        System.out.println("Order 1 exit: " + joinPoint.getSignature().getName());
        return result;
    }
}
```

`LoggingAspect` uses `@Order(2)`.

## Run

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

Key output:

```text
Order 1 enter: measure
Around: measure, result=Measured, Lab 7, elapsedNs=...
Order 1 exit: measure
Measured, Lab 7
```

## Common mistake

Assuming a larger `@Order` value runs first is wrong. Spring uses the lower
value first for entering around advice:

```java
@Order(10) // Inner in this example
@Order(1)  // Outer in this example
```

## Lab notes

### Part A: Theory behind the lab

```text
Order 1 enter
  -> Order 2 enter
  -> original measure
  -> Order 2 exit
  -> Order 1 exit
```

For before advice, lower precedence runs first. For around advice, lower
precedence wraps higher precedence advice. After advice executes in reverse
advice order.

The default behavior has no explicit precedence. This lab changes it by
marking `TracingAspect` first and `LoggingAspect` second.

### Part B: Play around with the lab

Run:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

1. Swap `@Order(1)` and `@Order(2)`. The enter/exit lines reverse:
   `LoggingAspect` becomes outer and `TracingAspect` inner.
2. Remove `@Order` from both aspects. The result is not guaranteed to be
   dependent on declaration order; do not rely on it.
3. Intentionally throw in `traceMeasure` before `proceed()`.
   `Order 1 exit` does not run, proving around advice can stop execution.
