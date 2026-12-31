# Lab 3: Inspect a join point

## APIs

| API | What it does | When to use it |
|---|---|---|
| `JoinPoint` | Describes the intercepted method invocation | Before, after, or around advice |
| `JoinPoint.getSignature()` | Returns the intercepted method signature | Read method name or declaring type |
| `JoinPoint.getArgs()` | Returns the invocation arguments | Inspect or validate parameters |
| `JoinPoint.getTarget()` | Returns the original target object | Read the bean behind the proxy |
| `JoinPoint.getThis()` | Returns the proxy exposing the method | Inspect or pass the active proxy |
| `Signature.getName()` | Returns the method name | Log or branch on the method |
| `Signature.getDeclaringTypeName()` | Returns the declaring class name | Confirm the matched type |

## Task

Extend `LoggingAspect` to print the method signature, arguments, target, and
proxy. The code goes in `LoggingAspect.java`; `AopApplication` changes its
greeting argument to `Lab 3`.

## Code

### `LoggingAspect.java`

```java
@Before("execution(* com.example.aop.domain.GreetingService.greet(String))")
public void beforeGreeting(JoinPoint joinPoint) {
    Signature signature = joinPoint.getSignature();
    System.out.println("Signature: " + signature.getName());
    System.out.println("Declaring type: " + signature.getDeclaringTypeName());
    System.out.println("Arguments: " + Arrays.toString(joinPoint.getArgs()));
    System.out.println("Target: " + joinPoint.getTarget().getClass().getName());
    System.out.println("Proxy: " + joinPoint.getThis().getClass().getName());
}
```

### `AopApplication.java`

```java
System.out.println(service.greet("Lab 3"));
```

Reuse `AppConfig`, `GreetingService`, and Maven configuration from Labs 1-2.

## Run

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

The exact CGLIB proxy class name may include a generated suffix, but the output
starts with the following:

```text
Signature: greet
Declaring type: com.example.aop.domain.GreetingService
Arguments: [Lab 3]
Target: com.example.aop.domain.GreetingService
Proxy: com.example.aop.domain.GreetingService$$SpringCGLIB$$
Hello, Lab 3
```

## Common mistake

Calling `joinPoint.getThis()` directly when no proxy is active is not valid in
some join-point contexts:

```java
joinPoint.getThis().getClass()
```

`getThis()` can be `null` for join points outside proxy invocation. In this
lab, the method call is intercepted by the Spring proxy, so check it:

```java
Object proxy = joinPoint.getThis();
System.out.println(proxy == null ? "No proxy" : proxy.getClass().getName());
```

Do not assume the proxy object is the original bean; use `getTarget()` for the
target bean.

## Lab notes

### Part A: Theory behind the lab

Spring AOP matches `greet(String)` and creates a join point for the call.
Advice receives that join point and can inspect the current invocation.

```text
caller
  -> proxy (getThis)
  -> match greet(String)
  -> before advice
  -> Signature: greet
  -> Args: [Lab 3]
  -> Target: GreetingService
  -> original greet method
```

`getSignature()` identifies the method. `getArgs()` returns the values passed
to it. `getTarget()` returns the original bean. `getThis()` returns the proxy
used for the current invocation.

The default behavior in Lab 2 printed only the signature name. This lab expands
the join-point information while keeping the same match and before-advice
timing.

### Part B: Play around with the lab

Run:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

1. Change the greeting argument to `"AOP"` and run again. `Arguments: [AOP]`
   and `Hello, AOP` prove that `getArgs()` shows the real invocation value.
2. Add `signature.getModifiers()`, and print `signature.toShortString()`.
   These use another `Signature` method and print a compact method description.
3. Intentionally change `getArgs()` to `joinPoint.getTarget().getClass()`.
   Printing that object in place of arguments breaks the experiment's meaning;
   restore `joinPoint.getArgs()` and its `Arrays.toString(...)`.
