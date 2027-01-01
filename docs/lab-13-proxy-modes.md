# Lab 13: Choose CGLIB or JDK proxies

## APIs

| API | What it does | When to use it |
|---|---|---|
| `@EnableAspectJAutoProxy` | Enables Spring AOP auto-proxying | Java configuration |
| `proxyTargetClass` | Forces CGLIB or allows JDK interface proxies | Choose class or interface proxy behavior |
| `AopUtils.isCglibProxy(Object)` | Reports whether an object is a CGLIB proxy | Verify proxy mode |
| `AopUtils.isJdkDynamicProxy(Object)` | Reports whether an object is a JDK proxy | Verify proxy mode |

## Customization point

Default: proxy type is selected based on the target and configuration.
`proxyTargetClass = true` forces CGLIB. `proxyTargetClass = false` allows JDK
proxies when a target implements an interface.

## Task

Add `GreetingApi`, implement it on `GreetingService`, force CGLIB, and print
proxy type detection.

## Code

### `GreetingApi.java`

```java
public interface GreetingApi {
    String greet(String name);
}
```

### `GreetingService.java`

```java
public class GreetingService implements GreetingApi {
    @Override
    public String greet(String name) {
        return "Hello, " + name;
    }
}
```

### `AppConfig.java`

```java
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class AppConfig {
}
```

### `AopApplication.java`

```java
GreetingService service = context.getBean(GreetingService.class);
GreetingApi greetingApi = context.getBean(GreetingApi.class);
System.out.println("CGLIB proxy: " + AopUtils.isCglibProxy(service));
System.out.println("JDK proxy: " + AopUtils.isJdkDynamicProxy(greetingApi));
```

## Run

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

Expected key output:

```text
CGLIB proxy: true
JDK proxy: false
```

## Common mistake

With `proxyTargetClass = true`, an interface lookup still returns the CGLIB
proxy. The proxy is both a `GreetingService` subclass and a `GreetingApi`
implementation.

With `proxyTargetClass = false`, lookup by `GreetingService.class` can fail
for a JDK-proxied bean because JDK proxy registration exposes interfaces, not
the concrete class:

```java
context.getBean(GreetingService.class)
```

Prefer:

```java
context.getBean(GreetingApi.class)
```

## Lab notes

### Part A: Theory behind the lab

Spring chooses or forces a proxy implementation:

```text
proxyTargetClass=true
  -> CGLIB proxy subclass
  -> visible as GreetingService
  -> visible as GreetingApi

proxyTargetClass=false
  -> JDK proxy if a suitable interface exists
  -> visible as GreetingApi
  -> concrete GreetingService methods outside GreetingApi may be hidden
```

### Part B: Play around with the lab

Run:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

1. Change `proxyTargetClass` to `false`.
   Run interface lookup and print JDK/CGLIB. JDK becomes `true`.
2. Add `proxyTargetClass = false`, then keep `getBean(GreetingService.class)`.
   The lookup may fail because JDK proxies expose interfaces.
3. Restore `proxyTargetClass = true`.
   Both interface and concrete-class lookups work for this bean.
