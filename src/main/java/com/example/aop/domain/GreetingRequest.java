package com.example.aop.domain;

import com.example.aop.annotation.AuditedRequest;

@AuditedRequest
public record GreetingRequest(String name) {
}
