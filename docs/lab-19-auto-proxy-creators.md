# Lab 19: Apply advice automatically

## APIs

| API | What it does | When to use it |
|---|---|---|
| `BeanNameAutoProxyCreator` | Proxies beans whose names match | Apply advice to selected bean names |
| `DefaultAdvisorAutoProxyCreator` | Finds advisors and proxies eligible beans | Advisor-based automatic proxying |
| `setBeanNames(...)` | Selects names for `BeanNameAutoProxyCreator` | Name-based proxy configuration |
| `setInterceptorNames(...)` | Registers advice/Interceptor beans | Attach advice to named beans |

## Customization point

Default: proxy creation comes from `@EnableAspectJAutoProxy`; no legacy
auto-proxy creator is configured. This lab adds one bean-name creator and one
advisor creator.

## Task

Register `BeanNameAutoProxyCreator` and `DefaultAdvisorAutoProxyCreator`,
then use a `NameMatchMethodPointcut` advisor.

## Code

```java
@Bean
public InterfaceBeforeAdvice interfaceBeforeAdvice() {
    return new InterfaceBeforeAdvice();
}

@Bean
public BeanNameAutoProxyCreator greetingBeanNameAutoProxyCreator() {
    BeanNameAutoProxyCreator creator = new BeanNameAutoProxyCreator();
    creator.setBeanNames("greetingService");
    creator.setInterceptorNames("interfaceBeforeAdvice");
    return creator;
}
```

```java
@Bean
public Advisor timedHelloAdvisor() {
    NameMatchMethodPointcut pointcut = new NameMatchMethodPointcut();
    pointcut.setMappedName("timedHello");
    return new DefaultPointcutAdvisor(pointcut, interfaceBeforeAdvice());
}

@Bean
public static DefaultAdvisorAutoProxyCreator defaultAdvisorAutoProxyCreator() {
    return new DefaultAdvisorAutoProxyCreator();
}
```

## Run

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

The result may include interface advice before calls matched by the named
creator and the exact `timedHello` advisor.

## Common mistake

Registering both `BeanNameAutoProxyCreator` and
`DefaultAdvisorAutoProxyCreator` for the same bean can cause duplicate
wrapping or duplicate advice. Use one automatic creator strategy unless you
intentionally separate target beans.

## Lab notes

### Part A: Theory behind the lab

```text
BeanNameAutoProxyCreator
  -> greetingService name match
  -> interfaceBeforeAdvice

DefaultAdvisorAutoProxyCreator
  -> find all Advisor beans
  -> timedHello exact method match
  -> interfaceBeforeAdvice
```

Both creators are Spring `BeanPostProcessor` customization points. They
inspect beans during container startup and wrap eligible targets.

### Part B: Play around with the lab

Run:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

1. Change `setBeanNames("greetingService")` to `"doesNotExist"`.
   The bean-name creator stops wrapping `GreetingService`.
2. Change `setMappedName("timedHello")` to `"measure"`.
   The default advisor creator applies before advice to `measure`.
3. Temporarily remove `DefaultAdvisorAutoProxyCreator`.
   Advisors stop being discovered automatically, although direct
   `ProxyFactory.addAdvisor(...)` still works.
