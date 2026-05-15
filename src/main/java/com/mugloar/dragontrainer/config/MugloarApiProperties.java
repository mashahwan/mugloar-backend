package com.mugloar.dragontrainer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "mugloar.api")
public record MugloarApiProperties(String baseUrl) {}
