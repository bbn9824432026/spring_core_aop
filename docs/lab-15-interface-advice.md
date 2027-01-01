# Lab 15: Implement Spring advice interfaces

## APIs

| API | What it does | When to use it |
|---|---|---|
| `MethodBeforeAdvice` | Runs before a method | Validation or method logging |
| `AfterReturningAdvice` | Runs after a normal return | Inspect or report results |
| `ThrowsAdvice` | Runs after a matching exception | Exception handling or logging |
| `ProxyFactory` | Builds a proxy directly | Programmatic proxy creation |
| `ProxyFactory.addAdvice(...)` | Registers advice on the proxy | Compose Spring AOP advice |

## Customization point

Default: ordinary Java method calls have no advice. This lab implements Spring
advice interfaces and registers them with `ProxyFactory`.

`ThrowsAdvice` is marker-like: implement a `throws` callback using a recognized
method name and exception parameter. Spring reflects and dispatches it.

## Task

Create one before, one after-returning, and one throwing advice implementation,
then attach all three to a `ProxyFactory` target.

## Code

```java
public class InterfaceBeforeAdvice implements MethodBeforeAdvice {
    public void before(Method method, Object[] args, Object target) {
        System.out.println("Interface before: " + method.getName());
    }
}
```

```java
public class InterfaceAfterReturningAdvice implements AfterReturningAdvice {
    public void afterReturning(Object returnValue, Method method,
                               Object[] args, Object target) {
        System.out.println("Interface after-returning: " + returnValue);
    }
}
```

```java
public class InterfaceThrowsAdvice implements ThrowsAdvice {
    public void afterThrowing(Method method, Object[] args,
                              Object target, IllegalArgumentException error) {
        System.out.println("Interface throws: " + error.getMessage());
    }
}
```

```java
ProxyFactory proxyFactory = new ProxyFactory(new GreetingService());
proxyFactory.setProxyTargetClass(true);
proxyFactory.addAdvice(new InterfaceBeforeAdvice());
proxyFactory.addAdvice(new InterfaceAfterReturningAdvice());
proxyFactory.addAdvice(new InterfaceThrowsAdvice());
GreetingService factoryProxy = (GreetingService) proxyFactory.getProxy();
```

## Run

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

Key output:

```text
Interface before: validate
Interface after-returning: Validated, Lab 15
Validated, Lab 15
Interface before: validate
Interface throws: Name is not allowed
Caught interface throws: Name is not allowed
```

## Common mistake

A `ThrowsAdvice` callback must use the recognized `afterThrowing` signature:

```java
public void afterThrowing(Method method, Object[] args,
                          Object target, IllegalArgumentException error)
```

Do not name it `throwsAdvice` or use a generic `Exception` parameter when the
intended callback is specifically for `IllegalArgumentException`.

## Lab notes

### Part A: Theory behind the lab

```text
ProxyFactory target
  -> add MethodBeforeAdvice
  -> add AfterReturningAdvice
  -> add ThrowsAdvice
  -> validate call
  -> before
  -> target returns or throws
  -> after-returning or throws
```

Spring AOP interface advice is registered directly rather than written as
AspectJ annotations. `ThrowsAdvice` callbacks are discovered by reflection.

### Part B: Play around with the lab

Run:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

1. Remove `InterfaceAfterReturningAdvice` from `ProxyFactory`.
   Successful calls no longer print the after-returning line.
2. Change the throws callback parameter to `RuntimeException`.
   `IllegalArgumentException` is a subtype, so it still matches.
3. Rename `afterThrowing` to `onThrow`.
   Spring does not recognize the callback and the exception line disappears.
