# Lab 17: Implement custom method pointcuts

## APIs

| API | What it does | When to use it |
|---|---|---|
| `Pointcut` | Combines class and method matchers | Define custom join-point selection |
| `MethodMatcher` | Matches a method | Select methods programmatically |
| `StaticMethodMatcherPointcut` | Provides a static method-matcher pointcut | Method matching based on signature or metadata |
| `NameMatchMethodPointcut` | Matches method names from Spring configuration | Small name-based pointcuts |

## Customization point

Default: Spring expression pointcuts cover many cases. This lab replaces
method-name matching with custom Java code and also uses Spring's name matcher.

## Task

Implement `ValidateMethodPointcut` and compare it with
`NameMatchMethodPointcut`.

## Code

### `ValidateMethodPointcut.java`

```java
public class ValidateMethodPointcut extends StaticMethodMatcherPointcut {
    @Override
    public boolean matches(Method method, Class<?> targetClass) {
        return "validate".equals(method.getName());
    }
}
```

### `AopApplication.java`

```java
ValidateMethodPointcut validatePointcut = new ValidateMethodPointcut();
NameMatchMethodPointcut namePointcut = new NameMatchMethodPointcut();
namePointcut.setMappedName("measure");

System.out.println("Custom validate match: "
        + validatePointcut.matches(
            GreetingService.class.getMethod("validate", String.class),
            GreetingService.class));
System.out.println("Name measure match: "
        + namePointcut.matches(
            GreetingService.class.getMethod("measure", String.class),
            GreetingService.class));
```

## Run

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

Key output:

```text
Custom validate match: true
Name measure match: true
```

## Common mistake

Returning `false` for every method or overriding the wrong matcher signature
silently prevents the custom pointcut from matching.

Use the static signature:

```java
boolean matches(Method method, Class<?> targetClass)
```

## Lab notes

### Part A: Theory behind the lab

`StaticMethodMatcherPointcut` provides both `Pointcut` and `MethodMatcher`
behavior. Spring calls `matches(method, targetClass)` once for static matching.

```text
method join point
  -> custom matches(method, targetClass)
  -> true: advice is eligible
  -> false: advice is skipped
```

`NameMatchMethodPointcut` is Spring's reusable name matcher. It is configured
with `setMappedName("measure")`.

### Part B: Play around with the lab

Run:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

1. Change `"validate"` to `"greet"` in `ValidateMethodPointcut`.
   `validate` matching becomes `false`.
2. Change `setMappedName("measure")` to `"g*"` and run.
   `NameMatchMethodPointcut` does not interpret `"g*"` as a wildcard; use
   exact names or `setMappedNames(...)`.
3. Intentionally always return `false`.
   Both custom eligibility calls can become false; restore the name check.
