# Lab 12: Create a custom annotation pointcut

## APIs

| API | What it does | When to use it |
|---|---|---|
| `@interface` | Defines a custom Java annotation | Mark methods for framework behavior |
| `@Target(METHOD)` | Limits annotation placement to methods | Create method-only markers |
| `@Retention(RUNTIME)` | Keeps annotation metadata for Spring inspection | Enable runtime pointcut matching |
| `@annotation(...)` | Matches methods carrying an annotation | Apply advice to custom-marked methods |
| `@Around` with annotation parameter | Reads annotation attributes while advice runs | Customize advice by annotation values |

## Customization point

Default: Java methods have no framework marker. This lab adds `@Timed`, whose
`label` attribute changes the advice output.

## Task

Create `@Timed(label = "greeting")`, add it to `timedHello(String)`, and read
it in around advice.

## Code

### `Timed.java`

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Timed {
    String label() default "method";
}
```

### `GreetingService.java`

```java
@Timed(label = "greeting")
public String timedHello(String name) {
    try {
        Thread.sleep(10);
    } catch (InterruptedException exception) {
        Thread.currentThread().interrupt();
    }
    return "Timed Hello, " + name;
}
```

### `LoggingAspect.java`

```java
@Around("@annotation(timed)")
public Object aroundTimed(ProceedingJoinPoint joinPoint, Timed timed) throws Throwable {
    long start = System.nanoTime();
    Object result = joinPoint.proceed();
    long elapsed = System.nanoTime() - start;
    System.out.println("Timed[" + timed.label() + "]: "
            + joinPoint.getSignature().getName()
            + ", elapsedNs=" + elapsed);
    return result;
}
```

## Run

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

Key output:

```text
Timed[greeting]: timedHello, elapsedNs=...
Timed Hello, Lab 12
```

## Common mistake

This annotation is not visible to Spring after compilation:

```java
@Retention(RetentionPolicy.CLASS)
public @interface Timed {
}
```

Use `RUNTIME`, so the `@annotation(...)` pointcut can inspect it.

## Lab notes

### Part A: Theory behind the lab

```text
@Timed annotation
  -> runtime metadata
  -> @annotation(timed) matches
  -> bind Timed instance
  -> timed advice reads label
  -> proceed target
  -> print elapsed
```

The custom annotation is application metadata. Spring AOP reads it at runtime
and binds the same annotation instance to the advice parameter named `timed`.

### Part B: Play around with the lab

Run:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

1. Change `label = "greeting"` to `"custom"` and run. The output label changes
   to `custom`.
2. Add `@Timed` to `normalize(String)` and run. The advice reads the default
   label `method`.
3. Temporarily change `RUNTIME` to `CLASS`. The annotation marker no longer
   remains available during Spring runtime matching, and the advice does not
   bind. Restore `RUNTIME`.
