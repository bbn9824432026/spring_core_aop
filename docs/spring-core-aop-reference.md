# Spring Core AOP Reference

This is the consolidated reference for the hands-on project. It explains the
APIs used in Labs 1-20. It covers Spring Core AOP with Java configuration,
not full AspectJ build-time weaving.

## 1. What Spring AOP does

Spring AOP adds behavior around existing Java method calls.

```text
caller
  -> Spring proxy
  -> advice
  -> original method
  -> advice
  -> caller
```

The common parts are:

- **Join point**: a method invocation that Spring can intercept.
- **Pointcut**: a rule that decides whether a join point matches.
- **Advice**: code that runs before, after, or around a matched method.
- **Aspect**: a class that contains pointcuts and advice.
- **Weaving**: connecting an aspect to a target. Spring Core AOP uses runtime
  proxy weaving.

Spring AOP normally intercepts calls made through a Spring bean proxy.
Calls made directly on `this` inside the target bean do not pass through the
proxy.

## 2. Project setup

The project uses:

- Java 17
- Spring Framework 6.2.19
- Maven
- AspectJ Weaver 1.9.27
- Spring Core without Spring Boot

Spring configuration:

```java
@Configuration
@ComponentScan("com.example.aop")
@EnableAspectJAutoProxy(proxyTargetClass = true, exposeProxy = true)
public class AppConfig {
}
```

`@Configuration` creates Java configuration.
`@ComponentScan` finds `@Component` and `@Aspect` classes.
`@EnableAspectJAutoProxy` enables AspectJ-style Spring AOP proxy creation.

Create and close the container:

```java
try (AnnotationConfigApplicationContext context =
             new AnnotationConfigApplicationContext(AppConfig.class)) {
    GreetingService service = context.getBean(GreetingService.class);
}
```

In Spring Boot, AOP auto-configuration normally replaces the explicit
`@EnableAspectJAutoProxy` annotation.

## 3. Beans and proxies

`@Component` registers a normal Spring bean:

```java
@Component
public class GreetingService {
}
```

`@Bean` explicitly registers the object returned by a method:

```java
@Bean
public GreetingService greetingService() {
    return new GreetingService();
}
```

A proxy is a wrapper object. The caller calls the proxy, and the proxy starts
the advice chain before invoking the original target.

`@EnableAspectJAutoProxy` does not mean full AspectJ weaving. It enables
Spring AOP to understand AspectJ-style pointcut expressions.

## 4. Aspect and advice

An aspect combines pointcuts and advice:

```java
@Aspect
@Component
public class LoggingAspect {
    @Before("execution(* com.example.aop.domain.GreetingService.greet(String))")
    public void beforeGreeting(JoinPoint joinPoint) {
        System.out.println(joinPoint.getSignature().getName());
    }
}
```

`@Aspect` marks the class as an aspect.
`@Component` registers it with Spring.
`@Before` runs before the method starts.

### Advice types

| Annotation | Runs |
|---|---|
| `@Before` | Before the matched method |
| `@After` | After success or exception |
| `@AfterReturning` | After a normal return |
| `@AfterThrowing` | After an exception |
| `@Around` | Before and after, and controls continuation |

Normal execution:

```text
@Before
  -> target method
  -> @AfterReturning
  -> @After
```

Exception execution:

```text
@Before
  -> target method throws
  -> @AfterThrowing
  -> @After
```

`@AfterReturning(returning = "result")` binds a result:

```java
@AfterReturning(
        pointcut = "execution(* ...GreetingService.validate(String))",
        returning = "result")
public void afterValidation(Object result) {
    System.out.println(result);
}
```

The advice parameter name must match `returning`.
The same rule applies to `throwing`.

## 5. JoinPoint

`JoinPoint` describes the current method invocation:

```java
public void advice(JoinPoint joinPoint) {
    joinPoint.getSignature();
    joinPoint.getArgs();
    joinPoint.getTarget();
    joinPoint.getThis();
}
```

| Method | Returns |
|---|---|
| `getSignature()` | The intercepted method signature |
| `getArgs()` | Method argument values |
| `getTarget()` | The original target bean |
| `getThis()` | The proxy for the current invocation |
| `getKind()` | The join-point kind |

Use `getTarget()` for the original bean and `getThis()` for the proxy.
Their values differ for CGLIB proxies.

## 6. Pointcut expressions

Pointcuts compare join points with rules.

### `execution`

Matches a method signature:

```java
execution(* com.example.aop.domain.GreetingService.greet(String))
```

Parts:

```text
execution(return-type package.class.method(parameter-types))
```

Common wildcards:

- `*` matches one part, such as a return type or method name
- `..` matches zero or more parameters
- `*` as a parameter pattern is a parameter wildcard

Examples:

```java
execution(* ...GreetingService.greet(..))
execution(* ...GreetingService.*(String))
execution(* ...GreetingService.*(..))
```

### `within`

Matches join points declared in a type:

```java
within(com.example.aop.domain.GreetingService)
```

### `target`

Matches the original target bean type:

```java
target(com.example.aop.domain.GreetingService)
```

### `bean`

Matches the Spring bean name:

```java
bean(greetingService)
bean(greeting*)
```

### `args`

Matches argument types:

```java
args(String)
```

### `@annotation`

Matches methods carrying a runtime annotation:

```java
@annotation(com.example.aop.annotation.Audited)
```

### `@target`

Matches annotations on the target class:

```java
@target(com.example.aop.annotation.Tracked)
```

### `@within`

Matches annotations on the declaring class:

```java
@within(com.example.aop.annotation.Tracked)
```

### `@args`

Matches annotations on the actual argument object's type:

```java
@args(com.example.aop.annotation.AuditedRequest)
```

The argument type annotation must have runtime retention.

### Combining expressions

```java
execution(...greet(..)) && args(String)
execution(...greet(..)) || execution(...farewell(..))
execution(...*(..)) && !@annotation(com.example.aop.annotation.Audited)
```

`&&` means both sides must match.
`||` means either side may match.
`!` means the side must not match.

## 7. Named pointcuts

Repeated expressions can be named:

```java
@Pointcut("execution(* com.example.aop.domain.GreetingService.*(..))")
public void anyGreetingServiceMethod() {
}

@Pointcut("anyGreetingServiceMethod() && args(String)")
public void serviceStringMethods() {
}

@Before("serviceStringMethods()")
public void beforeServiceStringMethod(JoinPoint joinPoint) {
    System.out.println(joinPoint.getSignature().getName());
}
```

Call a named pointcut with parentheses in advice expressions:

```java
@Before("serviceStringMethods()")
```

Pointcut methods are declarative method names. Their bodies are empty.

## 8. Around advice

`@Around` controls the entire method call:

```java
@Around("execution(* com.example.aop.domain.GreetingService.measure(String))")
public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
    long start = System.nanoTime();
    try {
        Object result = joinPoint.proceed();
        System.out.println(System.nanoTime() - start);
        return result;
    } catch (Throwable error) {
        throw error;
    }
}
```

`ProceedingJoinPoint.proceed()` calls the original method or next interceptor.
Not calling `proceed()` skips the target.

The advice may:

- Replace the argument:

```java
Object[] args = joinPoint.getArgs();
args[0] = "Changed";
return joinPoint.proceed(args);
```

- Replace the result:

```java
joinPoint.proceed();
return "Replaced";
```

- Recover an exception:

```java
try {
    return joinPoint.proceed();
} catch (IllegalArgumentException error) {
    return "Recovered";
}
```

## 9. Custom annotations

A custom annotation needs runtime retention for Spring AOP matching:

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Timed {
    String label() default "method";
}
```

Use it on a method:

```java
@Timed(label = "greeting")
public String timedHello(String name) {
    return "Timed Hello, " + name;
}
```

Match it and bind its value:

```java
@Around("@annotation(timed)")
public Object aroundTimed(
        ProceedingJoinPoint joinPoint,
        Timed timed) throws Throwable {
    System.out.println(timed.label());
    return joinPoint.proceed();
}
```

The advice parameter name `timed` must match `@annotation(timed)`.

## 10. Introductions

An introduction adds an interface to matching proxy targets.
It does not edit the original Java class.

```java
public interface GreetingCapabilities {
    String cheer(String name);
}

public class GreetingCapabilitiesImpl implements GreetingCapabilities {
    @Override
    public String cheer(String name) {
        return "Cheers, " + name;
    }
}
```

```java
@DeclareParents(
        value = "com.example.aop.domain.GreetingService+",
        defaultImpl = GreetingCapabilitiesImpl.class)
public GreetingCapabilities greetingCapabilities;
```

Use the introduced interface on the proxy:

```java
GreetingCapabilities capabilities =
        (GreetingCapabilities) service;
capabilities.cheer("Lab");
```

The `+` in `GreetingService+` includes the type and its subtypes.

## 11. Advice order

Use `@Order` to control aspect precedence:

```java
@Aspect
@Component
@Order(1)
public class TracingAspect {
}

@Aspect
@Component
@Order(2)
public class LoggingAspect {
}
```

Lower values execute earlier for enter/before behavior.
Higher values are inner for around advice.

```text
Order 1 enter
  -> Order 2 enter
  -> target
  -> Order 2 exit
  -> Order 1 exit
```

If `@Order` is absent, relative execution should not be assumed.

## 12. Proxy types

Spring has two main proxy types:

| Mode | Object | Main lookup |
|---|---|---|
| JDK dynamic | Implements interfaces | Interface beans |
| CGLIB | Subclass of target class | Interface or concrete-class beans |

Default JDK-versus-CGLIB behavior is selected from the target and proxy
configuration.

Force CGLIB:

```java
@EnableAspectJAutoProxy(proxyTargetClass = true)
```

Allow interface-based JDK proxies:

```java
@EnableAspectJAutoProxy(proxyTargetClass = false)
```

Detect the proxy:

```java
AopUtils.isCglibProxy(bean);
AopUtils.isJdkDynamicProxy(bean);
AopUtils.isAopProxy(bean);
```

Concrete-class lookup is reliable with CGLIB.
Interface lookup is reliable with JDK proxies.

## 13. Self-invocation

An external call enters the proxy:

```java
service.greet("Lab");
```

An internal call bypasses the proxy:

```java
public String directSelfCall(String name) {
    return greet(name);
}
```

Enable proxy exposure:

```java
@EnableAspectJAutoProxy(exposeProxy = true)
```

Then access the proxy explicitly:

```java
GreetingApi proxy = (GreetingApi) AopContext.currentProxy();
return proxy.greet(name);
```

Without `exposeProxy = true`, `AopContext.currentProxy()` throws
`IllegalStateException`.

Prefer a separate Spring bean call instead of adding proxy exposure unless
the code genuinely needs the proxy.

## 14. Spring AOP advice interfaces

Spring also provides direct advice interfaces.

### `MethodBeforeAdvice`

```java
public class BeforeAdvice implements MethodBeforeAdvice {
    @Override
    public void before(Method method, Object[] args, Object target) {
        System.out.println(method.getName());
    }
}
```

### `AfterReturningAdvice`

```java
public class ReturningAdvice implements AfterReturningAdvice {
    @Override
    public void afterReturning(
            Object returnValue,
            Method method,
            Object[] args,
            Object target) {
        System.out.println(returnValue);
    }
}
```

### `ThrowsAdvice`

`ThrowsAdvice` is marker interface. Its callback is discovered by reflection:

```java
public class ThrowingAdvice implements ThrowsAdvice {
    public void afterThrowing(
            Method method,
            Object[] args,
            Object target,
            IllegalArgumentException error) {
        System.out.println(error.getMessage());
    }
}
```

The method name must be `afterThrowing`.
The exception parameter type determines callback matching.

## 15. Method interceptors

`MethodInterceptor` is the low-level around-advice API:

```java
public class TimingInterceptor implements MethodInterceptor {
    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        long start = System.nanoTime();
        try {
            Object result = invocation.proceed();
            System.out.println(System.nanoTime() - start);
            return result;
        } catch (IllegalArgumentException error) {
            return "Recovered";
        }
    }
}
```

Key methods:

- `invocation.getMethod()`
- `invocation.getArguments()`
- `invocation.proceed()`

It is useful for controlling an entire interceptor chain. It can skip,
continue, retry, replace, or recover a call.

## 16. Custom pointcuts

`StaticMethodMatcherPointcut` creates a Java-based method matcher:

```java
public class ValidateMethodPointcut
        extends StaticMethodMatcherPointcut {
    @Override
    public boolean matches(Method method, Class<?> targetClass) {
        return "validate".equals(method.getName());
    }
}
```

Spring calls `matches(...)` to decide if advice applies.

`NameMatchMethodPointcut` provides exact Spring-configured name matching:

```java
NameMatchMethodPointcut pointcut = new NameMatchMethodPointcut();
pointcut.setMappedName("measure");
```

Use `setMappedNames(...)` for multiple exact names.
It does not treat `"g*"` as a wildcard.

## 17. Advisors

An advisor combines advice and matching:

```java
Advisor advisor = new DefaultPointcutAdvisor(
        validatePointcut,
        new InterfaceBeforeAdvice());
```

Without a pointcut, an advisor's advice may apply broadly.
With a pointcut, advice runs only for matching methods.

Register it on a `ProxyFactory`:

```java
ProxyFactory factory = new ProxyFactory(new GreetingService());
factory.setProxyTargetClass(true);
factory.addAdvisor(advisor);

GreetingService proxy = (GreetingService) factory.getProxy();
```

Other registration APIs are:

- `ProxyFactory.addAdvice(...)`
- `ProxyFactory.addAdvisor(...)`
- `BeanFactoryAdvisorRetrievalHelper`

## 18. Automatic proxy creators

Legacy Spring auto-proxy creators wrap eligible beans during container startup.

`BeanNameAutoProxyCreator` matches bean names:

```java
BeanNameAutoProxyCreator creator = new BeanNameAutoProxyCreator();
creator.setBeanNames("greetingService");
creator.setInterceptorNames("interfaceBeforeAdvice");
```

`DefaultAdvisorAutoProxyCreator` discovers advisor beans:

```java
DefaultAdvisorAutoProxyCreator creator =
        new DefaultAdvisorAutoProxyCreator();
creator.setProxyTargetClass(true);
```

Use only one automatic strategy per bean unless the extra wrapping is
intentional. In modern Java configuration, `@EnableAspectJAutoProxy` plus
`@Aspect` is usually simpler.

## 19. Runtime proxy configuration

`ProxyFactory` creates a proxy outside container bean processing:

```java
ProxyFactory factory = new ProxyFactory(new GreetingService());
factory.setProxyTargetClass(true);
factory.addAdvice(new InterfaceMethodInterceptor());

GreetingService proxy = (GreetingService) factory.getProxy();
```

`ProxyFactoryBean` registers a proxy factory as a Spring bean:

```java
@Bean
public ProxyFactoryBean greetingProxyFactory() {
    ProxyFactoryBean factory = new ProxyFactoryBean();
    factory.setTarget(new GreetingService());
    factory.setProxyTargetClass(true);
    factory.setInterceptorNames("interfaceBeforeAdvice");
    return factory;
}
```

Lookup `greetingProxyFactory` returns the product proxy.
Lookup `&greetingProxyFactory` returns the `ProxyFactoryBean` itself.

Inspect proxies through `Advised`:

```java
Advised advised = (Advised) proxy;
advised.isProxyTargetClass();
advised.getAdvisors();
advised.addAdvisor(advisor);
advised.removeAdvisor(advisor);
```

## 20. Complete customization reference

| Customization point | Default behavior | What to change | Registration |

|---|---|---|---|
| `@EnableAspectJAutoProxy` | No proxy config in plain Spring Core | `proxyTargetClass`, `exposeProxy` | Java `@Configuration` |
| `@Aspect` | No application aspects | Advice and pointcuts | `@Component` + `@Aspect` |
| `@Pointcut` | Expressions are repeated | Named reusable expressions | Aspect method |
| `@Order` | Relative aspect order is unspecified | Lower or higher precedence | Annotate aspect/advice owner |
| Custom annotation | Methods have no marker | Retention, target, attributes | `@annotation(...)` + aspect advice |
| `@DeclareParents` | Target implements original interfaces only | Interface plus default implementation | Aspect field |
| `proxyTargetClass` | Selected by Spring configuration | `true` CGLIB or `false` JDK | Auto-proxy annotation/property |
| `exposeProxy` | Proxy is not exposed in target | `true` | `@EnableAspectJAutoProxy` |
| Advice interfaces | Ordinary method calls | Before, return, or throwing behavior | Implement interface and register |
| `MethodInterceptor` | No interceptor chain | Around behavior | `addAdvice(...)` or interceptor names |
| `Pointcut` / `MethodMatcher` | Expression pointcuts only | Java matching logic | Implement and return from pointcut |
| `Advisor` | Advice is not associated with a matcher | Pointcut + advice | `ProxyFactory.addAdvisor(...)` |
| `BeanNameAutoProxyCreator` | No bean-name proxies | Bean names + interceptors | Register a bean |
| `DefaultAdvisorAutoProxyCreator` | No advisor discovery | Advisor beans | Register a static bean |
| `ProxyFactory` | No runtime proxy | Target + advice/advisors | Java code |
| `ProxyFactoryBean` | No factory-bean proxy | Target + interceptor names | `@Bean` registration |
| `Advised` | Proxy configuration is not normally modified | Advisors, target class, exclusion | Cast proxy and call API |

## 21. Common mistakes

### Advice is missing

Check:

1. `@EnableAspectJAutoProxy` is present in plain Spring Core.
2. The aspect is a Spring bean through `@Component`.
3. The target bean is obtained through Spring.
4. The method call enters the Spring proxy.
5. The pointcut actually matches.

### Self-invocation bypasses advice

An internal call such as `greet()` inside `GreetingService` bypasses the proxy.
Use a separate bean or expose and call the proxy explicitly.

### `@AfterReturning` does not run

The method must return normally.
Check that the `returning` name matches the advice parameter name.

### `@AfterThrowing` does not run

The target must throw an exception matching the callback parameter type.

### `proceed()` is missing

`@Around` and `MethodInterceptor` must call `proceed()` to run the target.

### JDK proxy lookup fails

Lookup by an interface for JDK proxies.
Lookup by the concrete class for CGLIB proxies.

### Annotation pointcut does not match

Use `@Retention(RetentionPolicy.RUNTIME)`.
Place the annotation on the correct target:

- Method annotation: `@annotation`
- Argument type annotation: `@args`
- Target class annotation: `@target`
- Declaring class annotation: `@within`

### Custom advice is applied twice

Do not combine `@EnableAspectJAutoProxy`, `BeanNameAutoProxyCreator`, and
`DefaultAdvisorAutoProxyCreator` for the same beans unless duplicates are
intentional.

## 22. Quick run and lookup commands

Build and run the project:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

The project also provides Labs 1-20 in `docs/lab-*.md`.
