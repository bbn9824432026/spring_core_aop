# Lab 7: Control a method with around advice

## APIs

| API | What it does | When to use it |
|---|---|---|
| `@Around` | Runs before and after a join point | Timing, retries, caching, or result replacement |
| `ProceedingJoinPoint` | Represents an invocation that can continue | Around advice |
| `ProceedingJoinPoint.proceed()` | Calls the original method | Continue normal execution |
| `ProceedingJoinPoint.getArgs()` | Returns the current arguments | Inspect or replace arguments |

## Task

Add `measure(String)` and surround it with timing around advice. The code goes
in `GreetingService`, `AopApplication`, and `LoggingAspect`.

## Code

### `GreetingService.java`

```java
public String measure(String name) {
    try {
        Thread.sleep(20);
    } catch (InterruptedException exception) {
        Thread.currentThread().interrupt();
    }
    return "Measured, " + name;
}
```

### `LoggingAspect.java`

```java
@Around("execution(* com.example.aop.domain.GreetingService.measure(String))")
public Object aroundMeasure(ProceedingJoinPoint joinPoint) throws Throwable {
    long start = System.nanoTime();
    try {
        Object result = joinPoint.proceed();
        long elapsed = System.nanoTime() - start;
        System.out.println("Around: " + joinPoint.getSignature().getName()
                + ", result=" + result + ", elapsedNs=" + elapsed);
        return result;
    } catch (Throwable error) {
        long elapsed = System.nanoTime() - start;
        System.out.println("Around: " + joinPoint.getSignature().getName()
                + ", error=" + error.getClass().getSimpleName()
                + ", elapsedNs=" + elapsed);
        throw error;
    }
}
```

### `AopApplication.java`

```java
System.out.println(service.measure("Lab 7"));
```

## Run

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

Example output:

```text
Around: measure, result=Measured, Lab 7, elapsedNs=21201234
Measured, Lab 7
```

The nanosecond value varies by machine.

## Common mistake

This advice runs but never invokes the original method:

```java
@Around("execution(* com.example.aop.domain.GreetingService.measure(String))")
public Object aroundMeasure(ProceedingJoinPoint joinPoint) {
    return "Stopped";
}
```

The target method is skipped. Continue it with:

```java
Object result = joinPoint.proceed();
```

Or document intentionally by replacing the return value.

## Lab notes

### Part A: Theory behind the lab

`@Around` is the only advice that controls the complete invocation:

```text
around advice
  -> record start
  -> proceed()
  -> original measure method
  -> return or throw
  -> record elapsed
  -> return result or rethrow
```

`ProceedingJoinPoint.proceed()` invokes the target. Calling it zero times skips
the target. Calling it once normally continues execution. A return value
is passed back to the caller unless advice throws or replaces it.

### Part B: Play around with the lab

Run:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

1. Replace `return result;` with `return "Replaced";`.
   The caller prints `Replaced`, proving around advice can change the return.
2. Add `Object[] args = joinPoint.getArgs(); args[0] = "Changed";`
   and call `joinPoint.proceed(args)`. The target receives `Changed`.
3. Temporarily remove `joinPoint.proceed()`. The output result becomes `null`
   only if your advice returns `null`, or no target output prints if it
   returns another value. Restore `proceed()` afterward.
