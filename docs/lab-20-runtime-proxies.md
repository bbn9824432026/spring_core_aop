# Lab 20: Build and inspect runtime proxies

## APIs

| API | What it does | When to use it |
|---|---|---|
| `ProxyFactory` | Builds and configures a proxy | Programmatic proxy creation |
| `Advised` | Inspects or changes proxy configuration | Read advisors and proxy mode |
| `Advised.getAdvisors()` | Returns active advisors | Verify attached behavior |
| `Advised.isProxyTargetClass()` | Reports CGLIB versus interface mode | Verify proxy class strategy |
| `ProxyFactoryBean` | Creates proxies through Spring bean configuration | Factory-bean proxy registration |

## Customization point

Default: proxy creation is hidden in Spring or `ProxyFactory`. This lab builds
a proxy directly and one through `ProxyFactoryBean`, then inspects the direct
proxy's `Advised` configuration.

## Task

Add a `ProxyFactoryBean` bean, inspect `Advised` metadata, and call the proxy
from `AopApplication`.

## Code

### `AppConfig.java`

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

### `AopApplication.java`

```java
GreetingService factoryBeanProxy =
        context.getBean("greetingProxyFactory", GreetingService.class);
System.out.println("Factory bean proxy: "
        + AopUtils.isAopProxy(factoryBeanProxy));

Advised advised = (Advised) advisorProxy;
System.out.println("Advised: " + (advised.isProxyTargetClass()
        ? "CGLIB target class"
        : "interface proxy"));
System.out.println("Advisors: " + advised.getAdvisors().length);
System.out.println(factoryBeanProxy.validate("Lab 20"));
```

## Run

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

Key output:

```text
Factory bean proxy: true
Advised: CGLIB target class
Advisors: 1
Interface before: validate
Validated, Lab 20
```

## Common mistake

Lookup by `context.getBean("greetingProxyFactory", ...)` normally returns the
product proxy, not the `ProxyFactoryBean` itself. Use `&greetingProxyFactory`
only to retrieve the factory bean:

```java
ProxyFactoryBean factory =
        context.getBean("&greetingProxyFactory", ProxyFactoryBean.class);
```

## Lab notes

### Part A: Theory behind the lab

```text
ProxyFactory
  -> add advisors/advice
  -> getProxy
  -> inspect through Advised

ProxyFactoryBean
  -> target + interceptor names
  -> bean proxy product
  -> getBean("greetingProxyFactory")
```

`Advised` exposes proxy configuration. `isProxyTargetClass()` reports CGLIB
mode, and `getAdvisors()` reports active advisor count.

### Part B: Play around with the lab

Run:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

1. Retrieve `&greetingProxyFactory` and print its class.
   It is the factory bean, not the product proxy.
2. Add another advisor to `advisorProxy` by using `advised.addAdvisor(...)`.
   `getAdvisors()` count increases.
3. Temporarily set `proxyFactory.setProxyTargetClass(false)` in
   `greetingProxyFactory`. For an interface proxy, `isProxyTargetClass()` becomes
   false; restore CGLIB afterward.
