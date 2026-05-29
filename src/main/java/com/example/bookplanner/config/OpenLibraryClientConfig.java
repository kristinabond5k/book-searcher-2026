package com.example.bookplanner.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class OpenLibraryClientConfig {

    @Bean
    RestClient openLibraryRestClient(RestClient.Builder builder, OpenLibraryProperties properties) {
        String base = properties.getBaseUrl().trim();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return builder.baseUrl(base).build();
    }
}
