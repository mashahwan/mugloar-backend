package com.mugloar.dragontrainer.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(MugloarApiProperties.class)
public class RestClientConfig {

    @Bean
    public RestClient mugloarRestClient(RestClient.Builder builder, MugloarApiProperties properties) {
        return builder.baseUrl(properties.baseUrl()).build();
    }
}
