# Lab 14: Expose the proxy and control self-invocation

## APIs

| API | What it does | When to use it |
|---|---|---|
| `@EnableAspectJAutoProxy(exposeProxy = true)` | Makes the active proxy available in target code | Self-invocation that must pass through advice |
| `AopContext.currentProxy()` | Returns the currently exposed Spring proxy | Call another proxied method from inside a target |
| `AopContext` | Provides proxy-access helpers | Rare internal cases where self-invocation must be intercepted |

## Customization point

Default: `exposeProxy` is `false`, and internal calls such as `greet(...)`
inside `GreetingService` bypass the proxy. With `exposeProxy = true`, an
explicit `AopContext.currentProxy()` call returns the active proxy.

## Task

Add direct and proxied self-call methods and expose the CGLIB proxy in
`AppConfig`.

## Code

```java
@EnableAspectJAutoProxy(proxyTargetClass = true, exposeProxy = true)
public class AppConfig {
}
```

```java
public String directSelfCall(String name) {
    return greet(name);
}

public String proxiedSelfCall(String name) {
    GreetingApi proxy = (GreetingApi) AopContext.currentProxy();
    return proxy.greet(name);
}
```

```java
System.out.println("Direct: " + service.directSelfCall("Lab 14"));
System.out.println("Proxied: " + service.proxiedSelfCall("Lab 14"));
```

## Run

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

Key output:

```text
Direct: Hello, Lab 14
Proxied: Hello, Lab 14
```

The direct call does not print the many `greet` advice matches; the proxied
call does.

## Common mistake

Calling `AopContext.currentProxy()` with `exposeProxy = false` throws:

```java
IllegalStateException: Cannot find current proxy
```

Enable:

```java
@EnableAspectJAutoProxy(exposeProxy = true)
```

## Lab notes

### Part A: Theory behind the lab

```text
external service.directSelfCall
  -> proxy for directSelfCall
  -> target directSelfCall
  -> this.greet(...) direct Java call
  -> no greet proxy/advice

external service.proxiedSelfCall
  -> proxy for proxiedSelfCall
  -> target proxiedSelfCall
  -> AopContext.currentProxy()
  -> proxy.greet(...)
  -> greet advice
```

Spring AOP proxies external calls. Internal calls use `this` and skip the
proxy. Exposing the proxy lets target code obtain and call the proxy explicitly.

### Part B: Play around with the lab

Run:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

1. Remove `exposeProxy = true`.
   `proxiedSelfCall` throws `IllegalStateException`; `directSelfCall` still
   returns normally.
2. Change `GreetingApi` to `GreetingService` in the proxy cast.
   CGLIB mode permits the concrete target class cast.
3. Call `greet("Lab 14")` directly from `AopApplication`.
   It enters the proxy; calling it inside `directSelfCall` bypasses it.
