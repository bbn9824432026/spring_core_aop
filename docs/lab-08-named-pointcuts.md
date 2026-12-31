# Lab 8: Define reusable named pointcuts

## APIs

| API | What it does | When to use it |
|---|---|---|
| `@Pointcut` | Names a reusable pointcut expression | Avoid repeated complex expressions |
| `&&` | Requires all combined pointcuts | Narrow a match |
| `||` | Accepts either combined pointcut | Broaden a match |
| `!` | Negates a pointcut | Exclude matching join points |

## Task

Extract common expressions into named pointcut methods and combine them in
`LoggingAspect`.

## Code

```java
@Pointcut("execution(* com.example.aop.domain.GreetingService.*(..))")
public void anyGreetingServiceMethod() {
}

@Pointcut("args(String)")
public void stringArgument() {
}

@Pointcut("@target(com.example.aop.annotation.Tracked)")
public void trackedTarget() {
}

@Pointcut("anyGreetingServiceMethod() && stringArgument()")
public void serviceStringMethods() {
}

@Before("serviceStringMethods()")
public void beforeNamedPointcut(JoinPoint joinPoint) {
    System.out.println("Named pointcut: " + joinPoint.getSignature().getName());
}

@Before("trackedTarget() || @within(com.example.aop.annotation.Tracked)")
public void beforeOrWithin(JoinPoint joinPoint) {
    System.out.println("OR/annotation pointcut: " + joinPoint.getSignature().getName());
}

@Before("anyGreetingServiceMethod() && !@annotation(com.example.aop.annotation.Audited)")
public void beforeUnAuditedServiceMethod(JoinPoint joinPoint) {
    System.out.println("NOT unaudited method: " + joinPoint.getSignature().getName());
}
```

## Run

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

Key successful output:

```text
Named pointcut: greet
OR/annotation pointcut: greet
NOT unaudited method: greet
Named pointcut: farewell
OR/annotation pointcut: farewell
NOT unaudited method: farewell
```

The `!@annotation(Audited)` advice does not run for `farewell` because
`farewell` carries `@Audited`.

## Common mistake

Referencing a pointcut outside the aspect with only its method name is wrong:

```java
@Before("serviceStringMethods")
```

A pointcut method is called in the expression:

```java
@Before("serviceStringMethods()")
```

## Lab notes

### Part A: Theory behind the lab

Pointcut declarations have no implementation body. They are reusable names for
expressions:

```text
anyGreetingServiceMethod()
  && stringArgument()
  -> serviceStringMethods()
  -> @Before

trackedTarget()
  || @within(Tracked)
  -> OR advice

anyGreetingServiceMethod()
  && !@annotation(Audited)
  -> exclude Audited methods
```

The default behavior is repeated pointcut text. Named pointcuts reduce
duplication and expose one place to change a rule.

### Part B: Play around with the lab

Run:

```bash
mvn clean compile exec:java -Dexec.mainClass=com.example.aop.AopApplication
```

1. Change `&&` in `serviceStringMethods` to `||`. It becomes broader and can
   match methods outside the original argument constraint.
2. Change `!@annotation(Audited)` to `@annotation(Audited)`.
   The exclusion advice now runs only for `farewell`.
3. Intentionally reference `"serviceStringMethods"` without parentheses.
   It is not a valid pointcut method call and application startup fails;
   restore `"serviceStringMethods()"`.
