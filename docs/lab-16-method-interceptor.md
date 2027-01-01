# Lab 16: Implement MethodInterceptor

## APIs

| API | What it does | When to use it |
|---|---|---|
| `MethodInterceptor` | Wraps method invocation | Around behavior for Spring AOP proxies |
| `MethodInvocation` | Represents the intercepted invocation | Inspect method and arguments |
| `MethodInvocation.proceed()` | Calls the next interceptor or target | Continue the invocation chain |

## Customization point

Default: method calls have no interceptor chain. This lab adds
`MethodInterceptor` to a `ProxyFactory` and controls success and exception
paths.

## Task

Implement `MethodInterceptor`, register it on a proxy, and prove it can time,
return, or recover from a target call.

## Code

```java
public class InterfaceMethodInterceptor implements MethodInterceptor {
    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        long start = System.nanoTime();
        try {
            Object result = invocation.proceed();
            System.out.println("MethodInterceptor: " + invocation.getMethod().getName()
                    + ", result=" + result
                    + ", elapsedNs=" + (System.nanoTime() - start));
            return result;
        } catch (IllegalArgumentException error) {
            System.out.println("MethodInterceptor recovered: " + error.getMessage());
            return "Interceptor recovered";
        }
    }
}
```

```java
ProxyFactory interceptorFactory = new ProxyFactory(new GreetingService());
interceptorFactory.setProxyTargetClass(true);
interceptorFactory.addAdvice(new InterfaceMethodInterceptor());
GreetingService interceptorProxy =
        (GreetingService) interceptorFactory.getProxy();

System.out.println(interceptorProxy.measure("Lab 16"));
System.out.println(interceptorProxy.validate("fail"));
```

## Run

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

Key output:

```text
MethodInterceptor: measure, result=Measured, Lab 16, elapsedNs=...
Measured, Lab 16
MethodInterceptor recovered: Name is not allowed
Interceptor recovered
```

## Common mistake

Not calling `invocation.proceed()` skips the target and every remaining
interceptor:

```java
return "Stopped";
```

Use:

```java
Object result = invocation.proceed();
```

## Lab notes

### Part A: Theory behind the lab

```text
method proxy
  -> MethodInterceptor.invoke
  -> invocation.proceed
  -> next interceptor or target
  -> result or exception
  -> return or recover
```

`MethodInvocation` is Spring/AOP Alliance's equivalent of the around-advice
continuation. The interceptor controls whether and how the chain continues.

### Part B: Play around with the lab

Run:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

1. Change the catch result to `"Replaced"`.
   The caller prints the replacement.
2. Remove `invocation.proceed()`.
   The target method is skipped.
3. Intentionally rethrow `error` from the catch.
   The caller receives `IllegalArgumentException` instead of a recovered value.
