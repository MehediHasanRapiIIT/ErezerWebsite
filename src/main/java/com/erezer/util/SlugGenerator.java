package com.erezer.util;

import org.springframework.stereotype.Component;

import java.util.function.Predicate;

@Component
public class SlugGenerator {

    public String generate(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .trim()
                .replaceAll("[\\s]+", "-")
                .replaceAll("-{2,}", "-");
    }

    public String generateUnique(String name, Predicate<String> existsCheck) {
        String base = generate(name);
        if (!existsCheck.test(base)) return base;
        // append short suffix on collision
        String candidate = base + "-" + Long.toHexString(System.currentTimeMillis()).substring(6);
        int attempts = 0;
        while (existsCheck.test(candidate) && attempts++ < 10) {
            candidate = base + "-" + Long.toHexString(System.nanoTime()).substring(6);
        }
        return candidate;
    }
}
