# Lab 18: Combine pointcuts and advice with advisors

## APIs

| API | What it does | When to use it |
|---|---|---|
| `Advisor` | Groups advice with optional matching behavior | Register reusable advice in a proxy |
| `DefaultPointcutAdvisor` | Combines a `Pointcut` and an advice object | Connect custom matching to Spring advice |
| `ProxyFactory.addAdvisor(...)` | Registers an advisor on a proxy | Programmatic advisor composition |

## Customization point

Default: advice has no association with a custom pointcut. This lab combines
`ValidateMethodPointcut` with `InterfaceBeforeAdvice` inside one
`DefaultPointcutAdvisor`.

## Task

Create a `DefaultPointcutAdvisor`, register it with `ProxyFactory`, and verify
that it affects only `validate`.

## Code

```java
Advisor validateAdvisor =
        new DefaultPointcutAdvisor(
                new ValidateMethodPointcut(),
                new InterfaceBeforeAdvice());

ProxyFactory advisorFactory = new ProxyFactory(new GreetingService());
advisorFactory.setProxyTargetClass(true);
advisorFactory.addAdvisor(validateAdvisor);

GreetingService advisorProxy =
        (GreetingService) advisorFactory.getProxy();

System.out.println(advisorProxy.validate("Lab 18"));
System.out.println(advisorProxy.measure("Lab 18"));
```

## Run

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

Key output:

```text
Interface before: validate
Validated, Lab 18
Measured, Lab 18
```

## Common mistake

Adding advice directly is not the same as adding an advisor:

```java
proxyFactory.addAdvice(new InterfaceBeforeAdvice());
```

That advice applies to every matched proxy method. To limit it, use:

```java
proxyFactory.addAdvisor(
        new DefaultPointcutAdvisor(validatePointcut, beforeAdvice));
```

## Lab notes

### Part A: Theory behind the lab

```text
DefaultPointcutAdvisor
  -> pointcut: validate method
  -> advice: InterfaceBeforeAdvice
  -> validate call: before advice runs
  -> measure call: pointcut false
```

An `Advisor` is the coupling between matching and behavior. A
`DefaultPointcutAdvisor` carries both values and uses them at proxy invocation.

### Part B: Play around with the lab

Run:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

1. Change the pointcut to match `measure`.
   Before advice moves to `measure` and leaves `validate`.
2. Replace `InterfaceBeforeAdvice` with `InterfaceAfterReturningAdvice`.
   Successful calls still match only `validate`, but after advice runs instead.
3. Temporarily make `ValidateMethodPointcut.matches(...)` return `false`.
   Neither method prints interface before advice; restore the name check.
