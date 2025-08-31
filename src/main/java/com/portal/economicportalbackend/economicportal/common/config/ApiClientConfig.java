package com.portal.economicportalbackend.economicportal.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
@EnableConfigurationProperties({
    ApiClientConfig.FredApiProperties.class,
    ApiClientConfig.AlphaVantageApiProperties.class,
    ApiClientConfig.FinnhubApiProperties.class
})
public class ApiClientConfig {

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(Duration.ofSeconds(5))
                .setReadTimeout(Duration.ofSeconds(30))
                .build();
    }

    @ConfigurationProperties(prefix = "fred.api")
    public static class FredApiProperties {
        private String baseUrl;
        private String key;
        private String fileType = "json";

        // Getters and Setters
        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
        
        public String getKey() { return key; }
        public void setKey(String key) { this.key = key; }
        
        public String getFileType() { return fileType; }
        public void setFileType(String fileType) { this.fileType = fileType; }
    }

    @ConfigurationProperties(prefix = "alphavantage.api")
    public static class AlphaVantageApiProperties {
        private String baseUrl;
        private String key;

        // Getters and Setters
        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
        
        public String getKey() { return key; }
        public void setKey(String key) { this.key = key; }
    }

    @ConfigurationProperties(prefix = "finnhub.api")
    public static class FinnhubApiProperties {
        private String baseUrl;
        private String key;

        // Getters and Setters
        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
        
        public String getKey() { return key; }
        public void setKey(String key) { this.key = key; }
    }
}