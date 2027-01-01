# Lab 9: Add an interface with @DeclareParents

## APIs

| API | What it does | When to use it |
|---|---|---|
| `@DeclareParents` | Adds an interface implementation to matched targets | Introduce behavior without changing a target class |
| `value` | Matches types that receive the introduction | Choose target classes or subtypes |
| `defaultImpl` | Supplies the implementation for the added interface | Provide a default mixin implementation |

## Task

Add `GreetingCapabilities` to `GreetingService` proxies through an aspect.
The code goes in `domain/GreetingCapabilities.java`,
`aspect/GreetingCapabilitiesImpl.java`, `LoggingAspect.java`, and
`AopApplication.java`.

## Code

### `GreetingCapabilities.java`

```java
public interface GreetingCapabilities {
    String cheer(String name);
}
```

### `GreetingCapabilitiesImpl.java`

```java
public class GreetingCapabilitiesImpl implements GreetingCapabilities {
    @Override
    public String cheer(String name) {
        return "Cheers, " + name;
    }
}
```

### `LoggingAspect.java`

```java
@DeclareParents(
        value = "com.example.aop.domain.GreetingService+",
        defaultImpl = GreetingCapabilitiesImpl.class)
public GreetingCapabilities greetingCapabilities;
```

### `AopApplication.java`

```java
GreetingCapabilities capabilities = (GreetingCapabilities) service;
System.out.println(capabilities.cheer("Lab 9"));
```

## Run

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

Key output:

```text
Cheers, Lab 9
```

## Common mistake

Casting a direct bean only works after the proxy has been introduced:

```java
GreetingCapabilities capabilities = (GreetingCapabilities) service;
```

Without `@DeclareParents`, `service` is not an instance of
`GreetingCapabilities` and the cast throws `ClassCastException`.

## Lab notes

### Part A: Theory behind the lab

An introduction modifies the interfaces implemented by matching proxies.
It does not alter the original Java class.

```text
GreetingService bean
  -> proxy
  -> @DeclareParents match
  -> add GreetingCapabilities
  -> delegate cheer(...) to GreetingCapabilitiesImpl
```

`value = "...GreetingService+"` matches `GreetingService` and its subtypes.
`defaultImpl` supplies the implementation object that backs the introduced
interface.

### Part B: Play around with the lab

Run:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

1. Change `cheer()` to `return "Cheers!"`; run again to prove the default
   implementation controls the introduced method.
2. Change `value` to
   `"com.example.aop.domain.GreetingRequest+"`. Casting `GreetingService`
   should then fail because it no longer matches.
3. Temporarily remove `@DeclareParents`. The cast throws
   `ClassCastException`, proving that the interface is not on the proxy.
