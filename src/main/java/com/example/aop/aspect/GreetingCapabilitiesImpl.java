package com.example.aop.aspect;

import com.example.aop.domain.GreetingCapabilities;

public class GreetingCapabilitiesImpl implements GreetingCapabilities {
    @Override
    public String cheer(String name) {
        return "Cheers, " + name;
    }
}
